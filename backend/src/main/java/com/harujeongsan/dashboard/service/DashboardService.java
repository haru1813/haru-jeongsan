package com.harujeongsan.dashboard.service;

import com.harujeongsan.attendance.domain.Attendance;
import com.harujeongsan.attendance.service.AttendanceService;
import com.harujeongsan.business.domain.Business;
import com.harujeongsan.contract.domain.ContractStatus;
import com.harujeongsan.dashboard.dto.DashboardResponse;
import com.harujeongsan.dashboard.dto.DashboardResponse.ScheduleItem;
import com.harujeongsan.dashboard.dto.DashboardResponse.TodayAttendance;
import com.harujeongsan.dashboard.dto.DashboardResponse.Todo;
import com.harujeongsan.dashboard.dto.DashboardResponse.TodoLevel;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.dto.EmployeeResponse;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.minwage.service.MinWageService;
import com.harujeongsan.payroll.dto.PayrollRowResponse;
import com.harujeongsan.payroll.service.PayrollService;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 대시보드 — 여러 도메인을 읽어 모으기만 하는 "조회 전용 조율자" (테이블 없음).
 * ★할 일 판단(법 위반·의무)은 서버 규칙이다★ — 화면에 두면 앱·웹·알림톡이 각자 다르게 판단하게 된다.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final EmployeeService employeeService;
    private final AttendanceService attendanceService;
    private final PayrollService payrollService;
    private final MinWageService minWageService;

    public DashboardResponse get(Business business) {
        LocalDate today = LocalDate.now();
        String month = YearMonth.from(today).toString();

        List<PayrollRowResponse> rows = payrollService.rows(business, month);
        Map<Long, Employee> employees = employeeService.list(business.getId()).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        Map<Long, Attendance> todayRecords = attendanceService.businessBetween(business.getId(), today, today).stream()
                .collect(Collectors.toMap(Attendance::getEmployeeId, Function.identity()));

        Integer minWage = minWageService.hourlyWageOf(today.getYear());

        return new DashboardResponse(
                month,
                rows.size(),
                rows.stream().mapToInt(r -> r.payroll().gross()).sum(),
                (int) rows.stream().filter(r -> r.employee().contractStatus() != ContractStatus.SIGNED).count(),
                (int) rows.stream().filter(PayrollRowResponse::sent).count(),
                todos(rows, employees, minWage, month),
                rows.stream().map(r -> {
                    Attendance a = todayRecords.get(r.employee().id());
                    return new TodayAttendance(r.employee().name(),
                            a == null ? null : a.getClockIn(), a == null ? null : a.getClockOut());
                }).toList(),
                List.of(
                        untilDay("급여 지급 · 명세서 교부", business.getPayday(), today),
                        untilDay("원천세 신고 · 납부", 10, today),
                        untilDay("4대보험료 납부", 10, today)));
    }

    private List<Todo> todos(List<PayrollRowResponse> rows, Map<Long, Employee> employees,
                             Integer minWage, String month) {
        List<Todo> todos = new ArrayList<>();
        for (PayrollRowResponse row : rows) {
            EmployeeResponse e = row.employee();
            Employee entity = employees.get(e.id());

            if (minWage != null && entity.hourlyRate() < minWage) {
                todos.add(new Todo(TodoLevel.VIOLATION,
                        "%s: 시급 %s — 최저임금(%s) 미달".formatted(e.name(), won(entity.hourlyRate()), won(minWage)),
                        "최저임금법 제6조", "/app/employees"));
            }
            if (e.contractStatus() == ContractStatus.NONE) {
                todos.add(new Todo(TodoLevel.DUTY, e.name() + " 근로계약서 미작성",
                        "근로기준법 제17조 · 서면 교부 의무", "/app/contracts"));
            }
            double monthlyHours = entity.monthlyHours();
            if (!e.insured() && monthlyHours >= 60) {
                todos.add(new Todo(TodoLevel.DUTY,
                        "%s: 월 약 %d시간 근무 — 4대보험 가입 대상인지 확인".formatted(e.name(), Math.round(monthlyHours)),
                        "월 60시간 이상 시 가입 대상", "/app/employees"));
            }
            if (e.contractStatus() == ContractStatus.SENT) {
                todos.add(new Todo(TodoLevel.PENDING, e.name() + " 근로계약서 서명 대기 중", null, "/app/contracts"));
            }
            if (!row.sent()) {
                todos.add(new Todo(TodoLevel.TASK, "%s %s 임금명세서 미발송".formatted(e.name(), month),
                        "근로기준법 제48조②", "/app/payroll"));
            }
        }
        // enum 은 선언 순서대로 비교된다 → VIOLATION 이 맨 위
        todos.sort(Comparator.comparing(Todo::level));
        return todos;
    }

    /** 매월 day 일까지 남은 날 (지났으면 다음 달). 31일인데 그달이 30일까지면 말일로 */
    private ScheduleItem untilDay(String name, int day, LocalDate today) {
        YearMonth ym = YearMonth.from(today);
        LocalDate target = ym.atDay(Math.min(day, ym.lengthOfMonth()));
        if (target.isBefore(today)) {
            YearMonth next = ym.plusMonths(1);
            target = next.atDay(Math.min(day, next.lengthOfMonth()));
        }
        return new ScheduleItem(name, target.getMonthValue() + "/" + target.getDayOfMonth(),
                ChronoUnit.DAYS.between(today, target));
    }

    private static String won(double amount) {
        return "%,d원".formatted(Math.round(amount));
    }
}
