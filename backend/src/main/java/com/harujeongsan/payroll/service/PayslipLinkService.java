package com.harujeongsan.payroll.service;

import com.harujeongsan.business.domain.Business;
import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.dto.EmployeeResponse;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.SecureTokens;
import com.harujeongsan.payroll.domain.Payslip;
import com.harujeongsan.payroll.dto.PublicPayslipResponse;
import com.harujeongsan.payroll.repository.PayslipRepository;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 문자 링크로 명세서 열기 — ★로그인 없이 토큰 하나가 열쇠★
 *
 * 토큰은 256비트 난수(64자 16진수)라 찍어서 맞힐 수 없다. 그래서 지켜야 할 것은:
 *   1) DB 에는 해시만 — 원문은 문자에만 있다
 *   2) 기간(30일)이 지나면 못 연다
 *   3) 이 토큰으로는 "이 명세서 한 장" 만 보인다 — 직원의 다른 달·다른 직원·사장님 데이터로 못 넘어간다
 *   4) 처음 연 시각을 남긴다 → 사장님에게는 "교부했다" 는 증거
 */
@Service
@RequiredArgsConstructor
public class PayslipLinkService {

    private static final Pattern TOKEN = Pattern.compile("[0-9a-f]{64}");

    private final PayslipRepository payslipRepository;
    private final PayrollService payrollService;
    private final EmployeeService employeeService;
    private final BusinessService businessService;

    @Transactional
    public PublicPayslipResponse open(String token) {
        // 형식이 틀린 것과 없는 것을 같은 문구로 — 어느 쪽인지 알려줄 이유가 없다
        if (token == null || !TOKEN.matcher(token).matches()) {
            throw notFound();
        }
        Payslip payslip = payslipRepository.findByLinkToken(SecureTokens.sha256Hex(token))
                .orElseThrow(PayslipLinkService::notFound);

        LocalDateTime now = LocalDateTime.now();
        if (payslip.isLinkExpired(now)) {
            throw new BusinessException(HttpStatus.GONE,
                    "열람 기간(30일)이 지났어요. 사장님께 명세서를 다시 보내달라고 해주세요");
        }
        payslip.markViewed(now);

        Employee employee = employeeService.get(payslip.getEmployeeId());
        Business business = businessService.get(payslip.getBusinessId());
        YearMonth month = YearMonth.parse(payslip.getPayMonth());
        return new PublicPayslipResponse(
                business.getName(),
                business.getPayday(),
                business.getSize(),
                payslip.getPayMonth(),
                payrollService.row(EmployeeResponse.forPayslipLink(employee), employee, business.getSize(), month, payslip));
    }

    private static BusinessException notFound() {
        return new BusinessException(HttpStatus.NOT_FOUND, "열 수 없는 링크예요. 주소를 끝까지 복사했는지 확인해 주세요");
    }
}
