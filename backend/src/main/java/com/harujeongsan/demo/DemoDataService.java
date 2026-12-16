package com.harujeongsan.demo;

import com.harujeongsan.attendance.domain.Attendance;
import com.harujeongsan.attendance.repository.AttendanceRepository;
import com.harujeongsan.auth.service.TokenService;
import com.harujeongsan.business.domain.Business;
import com.harujeongsan.business.domain.BusinessSize;
import com.harujeongsan.business.repository.BusinessRepository;
import com.harujeongsan.contract.dto.ContractRequest;
import com.harujeongsan.contract.dto.ContractSignRequest;
import com.harujeongsan.contract.service.ContractService;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.domain.PayType;
import com.harujeongsan.employee.repository.EmployeeRepository;
import com.harujeongsan.global.security.LoginUser;
import com.harujeongsan.global.security.Role;
import com.harujeongsan.owner.domain.Owner;
import com.harujeongsan.owner.repository.OwnerRepository;
import com.harujeongsan.owner.service.OwnerService;
import com.harujeongsan.payroll.service.PayrollService;
import jakarta.persistence.EntityManager;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 시연 데이터 — 매일 새벽 4시에 처음 상태로 되돌린다.
 * 날짜는 "지난달 1일 ~ 어제" 로 계산해서, 언제 들어와도 최근 기록처럼 보인다.
 * 이름과 번호(010-0000-000X)는 전부 지어낸 값이다.
 */
@Slf4j
@Service
@Profile("demo")
@RequiredArgsConstructor
public class DemoDataService {

    /** 로그인 화면에 적어 두는 공개 계정 (frontend/src/common/demo.ts 와 같은 값) */
    static final String LOGIN_ID = "demo_owner";
    private static final String PASSWORD = "demo1234";
    private static final String STAFF_PHONE = "01000000003";

    private static final Set<DayOfWeek> WEEKDAYS =
            Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);

    private final OwnerRepository ownerRepository;
    private final OwnerService ownerService;
    private final BusinessRepository businessRepository;
    private final EmployeeRepository employeeRepository;
    private final AttendanceRepository attendanceRepository;
    private final ContractService contractService;
    private final PayrollService payrollService;
    private final TokenService tokenService;
    private final EntityManager em;

    /** 지우고 새로 만드는 걸 한 트랜잭션으로 — 중간에 실패하면 예전 데이터가 그대로 남는다 */
    @Scheduled(cron = "0 0 4 * * *", zone = "Asia/Seoul")
    @Transactional
    public void reset() {
        Business business = demoBusiness();
        deleteAll(business.getId());

        LocalDate today = LocalDate.now();

        // 이가람: 계약·명세서까지 끝난 직원, 가끔 연장근무
        Employee garam = hire(business, "이가람", "01000000001", PayType.HOURLY, 11000, 5, 8, today.minusMonths(9), true);
        work(garam, today, WEEKDAYS, "09:00", "18:00", 60, true);
        sendContract(business, garam, "음료 제조·매장 관리", "09:00", 60);
        sign(garam);

        Employee narae = hire(business, "박나래", "01000000002", PayType.HOURLY, 10900, 3, 5, today.minusMonths(6), true);
        work(narae, today, Set.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY), "13:00", "18:30", 30, false);
        sendContract(business, narae, "계산·홀 서비스", "13:00", 30);
        sign(narae);

        // 최다온: 서명 대기 — 직원 화면으로 들어가면 직접 서명해 볼 수 있다
        Employee daon = hire(business, "최다온", STAFF_PHONE, PayType.MONTHLY, 2_600_000, 5, 8, today.minusMonths(3), true);
        work(daon, today, WEEKDAYS, "10:00", "19:00", 60, false);
        sendContract(business, daon, "매장 운영·재고 관리", "10:00", 60);

        // 정라온: 최저임금 미달 + 계약서 미작성 — 대시보드의 "법 위반" 경고를 보여준다
        Employee raon = hire(business, "정라온", "01000000004", PayType.HOURLY, 10000, 2, 6, today.minusMonths(2), false);
        work(raon, today, Set.of(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY), "17:00", "23:30", 30, false);

        String lastMonth = YearMonth.from(today).minusMonths(1).toString();
        for (Employee e : List.of(garam, narae, daon)) {
            payrollService.send(business, e.getId(), lastMonth);
        }
        log.info("시연 데이터를 새로 만들었습니다");
    }

    /** 로그인 화면의 "직원으로 둘러보기" 가 들어갈 직원 */
    @Transactional(readOnly = true)
    public LoginUser demoStaff() {
        return new LoginUser(employeeRepository.findLoginTargets(STAFF_PHONE).getFirst().getId(), Role.STAFF);
    }

    @Transactional
    public void unlockOwner() {
        ownerRepository.findByLoginId(LOGIN_ID).ifPresent(o -> o.getLoginAttempts().succeeded(LocalDateTime.now()));
    }

    /** 사장님·사업장은 지우지 않고 다시 쓴다. 방문자가 바꾼 사업장 설정만 되돌린다 */
    private Business demoBusiness() {
        Owner owner = ownerRepository.findByLoginId(LOGIN_ID)
                .orElseGet(() -> ownerService.join(LOGIN_ID, PASSWORD, "김사장", "01000000000"));
        Business business = businessRepository.findByOwnerId(owner.getId()).orElseGet(() -> {
            Business created = new Business(owner.getId(), "하루카페", BusinessSize.OVER_5, 10);
            created.approve(LocalDateTime.now());
            return businessRepository.save(created);
        });
        business.change("하루카페", BusinessSize.OVER_5, 10);
        return business;
    }

    private void deleteAll(Long businessId) {
        em.flush();
        for (Employee e : employeeRepository.findByBusinessIdOrderByIdAsc(businessId)) {
            tokenService.revokeAll(new LoginUser(e.getId(), Role.STAFF));
        }
        // FK 때문에 자식 먼저
        for (String entity : List.of("Contract", "Payslip", "Attendance", "Employee")) {
            em.createQuery("delete from " + entity + " x where x.businessId = :id")
                    .setParameter("id", businessId).executeUpdate();
        }
    }

    private Employee hire(Business business, String name, String phone, PayType payType, int wage,
                          int workDays, int workHours, LocalDate joinedOn, boolean insured) {
        return employeeRepository.save(Employee.builder()
                .businessId(business.getId()).name(name).phone(phone)
                .payType(payType).wage(wage).workDays(workDays).workHours(workHours)
                .joinedOn(joinedOn).insured(insured).build());
    }

    /** 지난달 1일부터 어제까지 근무 요일마다 한 줄. overtime 이면 9의 배수 날에 두 시간 더 일한다 */
    private void work(Employee e, LocalDate today, Set<DayOfWeek> days, String in, String out,
                      int breakMinutes, boolean overtime) {
        List<Attendance> records = new ArrayList<>();
        for (LocalDate d = today.minusMonths(1).withDayOfMonth(1); d.isBefore(today); d = d.plusDays(1)) {
            if (days.contains(d.getDayOfWeek())) {
                LocalTime clockOut = LocalTime.parse(out);
                if (overtime && d.getDayOfMonth() % 9 == 0) {
                    clockOut = clockOut.plusHours(2);
                }
                records.add(new Attendance(e.getBusinessId(), e.getId(), d, LocalTime.parse(in), clockOut, breakMinutes));
            }
        }
        attendanceRepository.saveAll(records);
    }

    private void sendContract(Business business, Employee e, String duty, String start, int breakMinutes) {
        contractService.send(business, e.getId(),
                new ContractRequest("하루카페 본점", duty, LocalTime.parse(start), breakMinutes, "일"));
    }

    private void sign(Employee e) {
        contractService.signMine(e, new ContractSignRequest(e.getName(), true), "127.0.0.1", "demo");
    }
}
