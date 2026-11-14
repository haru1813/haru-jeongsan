package com.harujeongsan.contract.service;

import com.harujeongsan.contract.domain.Contract;
import com.harujeongsan.contract.domain.ContractStatus;
import com.harujeongsan.contract.repository.ContractRepository;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.global.exception.BusinessException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContractService {

    private final ContractRepository contractRepository;
    private final EmployeeService employeeService;

    /**
     * 서명 요청 — 처음이면 새 줄, 서명 대기 중이면 다시 보내기, 이미 서명했으면 거절.
     * TODO 알림톡 발송 연동 (지금은 기록만 남긴다)
     */
    @Transactional
    public ContractStatus requestSignature(Long businessId, Long employeeId) {
        Employee employee = employeeService.getOwned(businessId, employeeId);
        LocalDateTime now = LocalDateTime.now();

        Contract latest = contractRepository.findFirstByEmployeeIdOrderByIdDesc(employee.getId()).orElse(null);
        if (latest == null) {
            contractRepository.save(new Contract(businessId, employee.getId(), now));
        } else if (latest.getStatus() == ContractStatus.SENT) {
            latest.resend(now);
        } else {
            throw new BusinessException(HttpStatus.CONFLICT, "이미 서명을 마친 직원이에요");
        }
        log.info("[알림톡 흉내] 근로계약서 서명 요청 → 직원 {}", employee.getId());
        return ContractStatus.SENT;
    }

    /** 직원 본인 서명 — employeeId 는 토큰에서 온 값만 */
    @Transactional
    public void signLatest(Long employeeId) {
        contractRepository.findFirstByEmployeeIdOrderByIdDesc(employeeId)
                .orElseThrow(() -> new BusinessException(HttpStatus.CONFLICT, "서명할 계약서가 없어요"))
                .sign(LocalDateTime.now());
    }

    public ContractStatus latestStatus(Long employeeId) {
        return contractRepository.findFirstByEmployeeIdOrderByIdDesc(employeeId)
                .map(Contract::getStatus)
                .orElse(ContractStatus.NONE);
    }

    public boolean hasContract(Long employeeId) {
        return contractRepository.existsByEmployeeId(employeeId);
    }
}
