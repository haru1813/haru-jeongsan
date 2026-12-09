package com.harujeongsan.contract.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.harujeongsan.business.domain.Business;
import com.harujeongsan.contract.domain.Contract;
import com.harujeongsan.contract.domain.ContractStatus;
import com.harujeongsan.contract.domain.ContractTerms;
import com.harujeongsan.contract.dto.ContractRequest;
import com.harujeongsan.contract.dto.ContractResponse;
import com.harujeongsan.contract.dto.ContractSignRequest;
import com.harujeongsan.contract.repository.ContractRepository;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.SecureTokens;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 근로계약서 — 작성 · 서명 요청 · 서명 · 열람.
 *
 * 증빙이 되려면 세 가지가 남아야 한다:
 *   1) 무엇에  — 보낸 순간의 내용(terms) + 그 해시(terms_hash)
 *   2) 누가    — 직원이 직접 입력한 이름 (계약서의 근로자 이름과 같아야 서명된다)
 *   3) 언제·어디서 — 서명 시각 · IP · 브라우저
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractService {

    static final int LINK_VALID_DAYS = 30;

    private final ContractRepository contractRepository;
    private final EmployeeService employeeService;
    private final ContractNotifier contractNotifier;
    private final ObjectMapper objectMapper;

    /**
     * 사장님 → 직원: 계약서 보내기.
     *   최근 계약서가 서명 대기 중이면 → 그 줄을 고쳐서 다시 보낸다 (옛 링크는 죽는다)
     *   없거나 이미 서명했으면 → 새 줄 (처음 계약 / 변경 계약)
     */
    @Transactional
    public void send(Business business, Long employeeId, ContractRequest request) {
        Employee employee = employeeService.getOwned(business.getId(), employeeId);
        ContractTerms terms = ContractTerms.draft(business, employee, request.workplace(), request.duty(),
                request.startTime(), request.breakMinutes(), request.weeklyHoliday());
        String json = toJson(terms);

        LocalDateTime now = LocalDateTime.now();
        String token = SecureTokens.randomHex64();
        String tokenHash = SecureTokens.sha256Hex(token);
        LocalDateTime expiresAt = now.plusDays(LINK_VALID_DAYS);

        Contract latest = contractRepository.findFirstByEmployeeIdOrderByIdDesc(employee.getId()).orElse(null);
        if (latest != null && latest.getStatus() == ContractStatus.SENT) {
            latest.rewrite(json, SecureTokens.sha256Hex(json), now, tokenHash, expiresAt);
        } else {
            contractRepository.save(new Contract(business.getId(), employee.getId(), json,
                    SecureTokens.sha256Hex(json), now, tokenHash, expiresAt));
        }
        contractNotifier.send(business, employee, token);
    }

    /** 사장님 화면 — 내 사업장 직원의 최근 계약서 (없으면 빈 값) */
    public Optional<ContractResponse> latestOf(Long businessId, Long employeeId) {
        Employee employee = employeeService.getOwned(businessId, employeeId);
        return contractRepository.findFirstByEmployeeIdOrderByIdDesc(employee.getId()).map(this::toResponse);
    }

    /** 직원 화면 — employeeId 는 토큰에서 온 값만 */
    @Transactional
    public ContractResponse openMine(Long employeeId) {
        Contract contract = latestOrThrow(employeeId);
        contract.markViewed(LocalDateTime.now());
        return toResponse(contract);
    }

    @Transactional
    public void signMine(Employee me, ContractSignRequest request, String ip, String userAgent) {
        sign(latestOrThrow(me.getId()), me, request, ip, userAgent);
    }

    /**
     * 서명 — 직원 화면과 문자 링크가 같이 쓴다.
     * 내용이 보낸 그대로인지(해시) 확인하고, 이름이 계약서의 근로자 이름과 같을 때만 서명된다.
     */
    void sign(Contract contract, Employee employee, ContractSignRequest request, String ip, String userAgent) {
        if (!contract.hasTerms()) {
            throw new BusinessException(HttpStatus.CONFLICT, "내용이 없는 예전 계약서예요. 사장님께 다시 보내달라고 해주세요");
        }
        verifyIntegrity(contract);
        String signedName = request.signedName().trim();
        if (!sameName(signedName, employee.getName())) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "계약서에 적힌 근로자 이름과 똑같이 입력해 주세요");
        }
        contract.sign(LocalDateTime.now(), signedName, ip, userAgent);
    }

    ContractResponse toResponse(Contract c) {
        ContractTerms terms = null;
        if (c.hasTerms()) {
            verifyIntegrity(c);
            terms = fromJson(c.getTerms());
        }
        return new ContractResponse(c.getStatus(), terms, c.getTermsHash(),
                c.getSentAt(), c.getViewedAt(), c.getSignedAt(), c.getSignedName());
    }

    public ContractStatus latestStatus(Long employeeId) {
        return contractRepository.findFirstByEmployeeIdOrderByIdDesc(employeeId)
                .map(Contract::getStatus)
                .orElse(ContractStatus.NONE);
    }

    public boolean hasContract(Long employeeId) {
        return contractRepository.existsByEmployeeId(employeeId);
    }

    private Contract latestOrThrow(Long employeeId) {
        return contractRepository.findFirstByEmployeeIdOrderByIdDesc(employeeId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "아직 받은 계약서가 없어요"));
    }

    /**
     * 저장된 내용의 해시를 다시 계산해 비교 — DB 를 직접 고친 흔적이 있으면 보여주지도, 서명받지도 않는다.
     * (해시와 내용을 같이 고치면 못 잡는다. 그건 서명 시점 해시를 직원 쪽에도 남기는 다음 단계의 몫)
     */
    private void verifyIntegrity(Contract c) {
        if (!SecureTokens.sha256Hex(c.getTerms()).equals(c.getTermsHash())) {
            log.error("근로계약서 내용 해시 불일치 — contract id {}", c.getId());
            throw new BusinessException(HttpStatus.CONFLICT, "계약서 내용을 확인할 수 없어요. 사장님께 문의해 주세요");
        }
    }

    /** "김 직원" 과 "김직원" 은 같은 이름으로 본다 — 띄어쓰기만 무시 */
    private static boolean sameName(String typed, String registered) {
        return typed.replaceAll("\\s+", "").equals(registered.replaceAll("\\s+", ""));
    }

    private String toJson(ContractTerms terms) {
        try {
            return objectMapper.writeValueAsString(terms);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private ContractTerms fromJson(String json) {
        try {
            return objectMapper.readValue(json, ContractTerms.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }
}
