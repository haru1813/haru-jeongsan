package com.harujeongsan.contract.service;

import com.harujeongsan.contract.domain.Contract;
import com.harujeongsan.contract.dto.ContractResponse;
import com.harujeongsan.contract.dto.ContractSignRequest;
import com.harujeongsan.contract.repository.ContractRepository;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.SecureTokens;
import java.time.LocalDateTime;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 문자 링크(/c/토큰)로 계약서 열기 · 서명 — 로그인 없이 토큰이 열쇠 (PayslipLinkService 와 같은 규칙).
 * 이 토큰으로는 "이 계약서 한 장" 만 보이고, 이 계약서에만 서명할 수 있다.
 */
@Service
@RequiredArgsConstructor
public class ContractLinkService {

    private static final Pattern TOKEN = Pattern.compile("[0-9a-f]{64}");

    private final ContractRepository contractRepository;
    private final ContractService contractService;
    private final EmployeeService employeeService;

    @Transactional
    public ContractResponse open(String token) {
        Contract contract = find(token);
        contract.markViewed(LocalDateTime.now());
        return contractService.toResponse(contract);
    }

    @Transactional
    public void sign(String token, ContractSignRequest request, String ip, String userAgent) {
        Contract contract = find(token);
        contractService.sign(contract, employeeService.get(contract.getEmployeeId()), request, ip, userAgent);
    }

    private Contract find(String token) {
        // 형식이 틀린 것과 없는 것을 같은 문구로 — 어느 쪽인지 알려줄 이유가 없다
        if (token == null || !TOKEN.matcher(token).matches()) {
            throw notFound();
        }
        Contract contract = contractRepository.findByLinkToken(SecureTokens.sha256Hex(token))
                .orElseThrow(ContractLinkService::notFound);
        if (contract.isLinkExpired(LocalDateTime.now())) {
            throw new BusinessException(HttpStatus.GONE,
                    "열람 기간(30일)이 지났어요. 사장님께 계약서를 다시 보내달라고 해주세요");
        }
        return contract;
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, "열 수 없는 링크예요. 주소를 끝까지 복사했는지 확인해 주세요");
    }
}
