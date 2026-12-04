package com.harujeongsan.payroll.service;

import com.harujeongsan.attendance.domain.Attendance;
import com.harujeongsan.attendance.service.AttendanceService;
import com.harujeongsan.business.domain.Business;
import com.harujeongsan.business.domain.BusinessSize;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.dto.EmployeeResponse;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.SecureTokens;
import com.harujeongsan.payroll.domain.Payroll;
import com.harujeongsan.payroll.domain.Payslip;
import com.harujeongsan.payroll.dto.PayrollRowResponse;
import com.harujeongsan.payroll.repository.PayslipRepository;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PayrollService {

    private static final int LINK_VALID_DAYS = 30;

    private final PayslipRepository payslipRepository;
    private final EmployeeService employeeService;
    private final AttendanceService attendanceService;
    private final PayslipNotifier payslipNotifier;

    /** 사장님 급여 화면 — 직원 전원의 그 달 급여 */
    public List<PayrollRowResponse> rows(Business business, String month) {
        YearMonth ym = parseMonth(month);
        Map<Long, Payslip> sent = payslipRepository.findByBusinessIdAndPayMonth(business.getId(), ym.toString())
                .stream().collect(Collectors.toMap(Payslip::getEmployeeId, Function.identity()));

        // 화면용(계약 상태 포함)과 계산용(엔티티)을 각각 한 번씩만 읽어서 id 로 맞춘다
        Map<Long, Employee> entities = employeeService.list(business.getId()).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));

        // ※ 출퇴근은 직원마다 한 번씩 조회한다 — 5~30인 사업장 기준이라 단순함을 택했다
        return employeeService.listWithContractStatus(business.getId()).stream()
                .map(e -> row(e, entities.get(e.id()), business.getSize(), ym, sent.get(e.id())))
                .toList();
    }

    /** 명세서 발송 — 그 순간 금액을 저장한다. 이미 보냈으면 그대로 둔다 (두 번 눌러도 한 장) */
    @Transactional
    public void send(Business business, Long employeeId, String month) {
        YearMonth ym = parseMonth(month);
        Employee employee = employeeService.getOwned(business.getId(), employeeId);
        if (payslipRepository.findByEmployeeIdAndPayMonth(employee.getId(), ym.toString()).isPresent()) {
            return;
        }
        Payroll payroll = calculate(employee, business.getSize(), ym);
        LocalDateTime now = LocalDateTime.now();
        String token = SecureTokens.randomHex64();
        payslipRepository.save(new Payslip(business.getId(), employee.getId(), ym.toString(), payroll,
                now, SecureTokens.sha256Hex(token), now.plusDays(LINK_VALID_DAYS)));
        payslipNotifier.send(business, employee, ym, token);
        log.info("{} 임금명세서 발송 → 직원 {}", ym, employee.getId());
    }

    /**
     * 링크 다시 보내기 — 기간이 지났거나 직원이 문자를 지웠을 때.
     * 금액은 그대로(이미 교부한 명세서), 링크 토큰만 새로 만들고 예전 링크는 못 쓰게 된다.
     */
    @Transactional
    public void resend(Business business, Long employeeId, String month) {
        YearMonth ym = parseMonth(month);
        Employee employee = employeeService.getOwned(business.getId(), employeeId);
        Payslip payslip = payslipRepository.findByEmployeeIdAndPayMonth(employee.getId(), ym.toString())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "아직 보내지 않은 명세서예요"));
        String token = SecureTokens.randomHex64();
        payslip.reissueLink(SecureTokens.sha256Hex(token), LocalDateTime.now().plusDays(LINK_VALID_DAYS));
        payslipNotifier.send(business, employee, ym, token);
        log.info("{} 임금명세서 링크 재발송 → 직원 {}", ym, employee.getId());
    }

    /** 직원 본인 명세서 — 보낸 것만 볼 수 있고, 처음 열면 열람 시각을 남긴다 */
    @Transactional
    public PayrollRowResponse myPayslip(Employee employee, EmployeeResponse employeeResponse,
                                        BusinessSize size, String month) {
        YearMonth ym = parseMonth(month);
        Payslip payslip = payslipRepository.findByEmployeeIdAndPayMonth(employee.getId(), ym.toString())
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "아직 받은 명세서가 없어요"));
        payslip.markViewed(LocalDateTime.now());
        return row(employeeResponse, employee, size, ym, payslip);
    }

    public Payroll calculate(Employee employee, BusinessSize size, YearMonth month) {
        return PayrollCalculator.calculate(employee, attendanceService.monthOf(employee.getId(), month), size);
    }

    public boolean isSent(Long employeeId, YearMonth month) {
        return payslipRepository.findByEmployeeIdAndPayMonth(employeeId, month.toString()).isPresent();
    }

    public boolean hasPayslip(Long employeeId) {
        return payslipRepository.existsByEmployeeId(employeeId);
    }

    /** 같은 패키지의 PayslipLinkService 도 쓴다 (링크 열람 화면) */
    PayrollRowResponse row(EmployeeResponse response, Employee employee, BusinessSize size,
                           YearMonth month, Payslip payslip) {
        List<Attendance> records = attendanceService.monthOf(employee.getId(), month);
        if (payslip == null) {
            return new PayrollRowResponse(response, PayrollCalculator.calculate(employee, records, size),
                    false, null, null);
        }
        return new PayrollRowResponse(response, payslip.toPayroll(records.size(), employee.hourlyRate()),
                true, payslip.getSentAt(), payslip.getViewedAt());
    }

    /** "2026-11" 만 받는다 */
    public static YearMonth parseMonth(String month) {
        try {
            return YearMonth.parse(month);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new BusinessException("월을 2026-11 형식으로 입력하세요");
        }
    }
}
