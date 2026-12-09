package com.harujeongsan.staff.service;

import com.harujeongsan.attendance.domain.Attendance;
import com.harujeongsan.attendance.service.AttendanceService;
import com.harujeongsan.business.domain.Business;
import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.contract.domain.ContractStatus;
import com.harujeongsan.contract.dto.ContractResponse;
import com.harujeongsan.contract.dto.ContractSignRequest;
import com.harujeongsan.contract.service.ContractService;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.dto.EmployeeResponse;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.payroll.dto.PayrollRowResponse;
import com.harujeongsan.payroll.service.PayrollCalculator;
import com.harujeongsan.payroll.service.PayrollService;
import com.harujeongsan.staff.dto.StaffHomeResponse;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 직원 화면. ★어떤 메서드도 "요청에서 온 직원 ID" 를 받지 않는다★
 * 컨트롤러가 토큰의 LoginUser.id 만 넘긴다 — 주소·body 의 ID 를 바꿔 동료 급여를 보는 IDOR 를 원천 차단.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StaffService {

    private static final String[] DOW = {"월", "화", "수", "목", "금", "토", "일"};

    private final EmployeeService employeeService;
    private final BusinessService businessService;
    private final AttendanceService attendanceService;
    private final ContractService contractService;
    private final PayrollService payrollService;

    public StaffHomeResponse home(Long myId) {
        Employee me = employeeService.get(myId);
        Business business = businessService.get(me.getBusinessId());
        LocalDate today = LocalDate.now();
        LocalDate monday = PayrollCalculator.mondayOf(today);

        Map<LocalDate, Attendance> records = attendanceService.between(me.getId(), monday, monday.plusDays(6)).stream()
                .collect(Collectors.toMap(Attendance::getWorkDate, Function.identity()));

        List<StaffHomeResponse.Day> week = IntStream.range(0, 7).mapToObj(i -> {
            LocalDate date = monday.plusDays(i);
            Attendance r = records.get(date);
            int minutes = r == null ? 0 : PayrollCalculator.dayMinutes(r).worked();
            return new StaffHomeResponse.Day(date, DOW[i], minutes, r != null && r.isWorking());
        }).toList();

        Attendance todayRecord = records.get(today);
        YearMonth month = YearMonth.from(today);

        return new StaffHomeResponse(
                business.getName(),
                business.getSize(),
                business.getPayday(),
                me.getName(),
                contractService.latestStatus(me.getId()),
                todayRecord == null ? null : new StaffHomeResponse.Today(todayRecord.getClockIn(), todayRecord.getClockOut()),
                week,
                week.stream().mapToInt(StaffHomeResponse.Day::minutes).sum(),
                new StaffHomeResponse.PayslipStatus(month.toString(), payrollService.isSent(me.getId(), month)));
    }

    @Transactional
    public String clock(Long myId) {
        return attendanceService.clock(employeeService.get(myId));
    }

    /** 내 최근 계약서 — 열면 열람 시각이 남는다 */
    @Transactional
    public ContractResponse contract(Long myId) {
        return contractService.openMine(employeeService.get(myId).getId());
    }

    @Transactional
    public void signContract(Long myId, ContractSignRequest request, String ip, String userAgent) {
        contractService.signMine(employeeService.get(myId), request, ip, userAgent);
    }

    @Transactional
    public PayrollRowResponse payslip(Long myId, String month) {
        Employee me = employeeService.get(myId);
        Business business = businessService.get(me.getBusinessId());
        ContractStatus status = contractService.latestStatus(me.getId());
        return payrollService.myPayslip(me, EmployeeResponse.of(me, status), business.getSize(), month);
    }
}
