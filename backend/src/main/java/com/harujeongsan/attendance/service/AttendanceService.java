package com.harujeongsan.attendance.service;

import com.harujeongsan.attendance.domain.Attendance;
import com.harujeongsan.attendance.dto.AttendanceRequest;
import com.harujeongsan.attendance.dto.AttendanceResponse;
import com.harujeongsan.attendance.repository.AttendanceRepository;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeService employeeService;

    // ── 사장님 ────────────────────────────────────────────

    public List<AttendanceResponse> recent(Long businessId, int limit) {
        return attendanceRepository
                .findByBusinessIdOrderByWorkDateDescClockInDesc(businessId, Limit.of(Math.min(limit, 200)))
                .stream().map(AttendanceResponse::from).toList();
    }

    @Transactional
    public AttendanceResponse add(Long businessId, AttendanceRequest request) {
        Employee employee = employeeService.getOwned(businessId, request.employeeId()); // 남의 직원이면 404
        if (attendanceRepository.existsByEmployeeIdAndWorkDate(employee.getId(), request.date())) {
            throw new BusinessException(HttpStatus.CONFLICT, "그날 기록이 이미 있어요");
        }
        Attendance saved = attendanceRepository.save(new Attendance(businessId, employee.getId(), request.date(),
                request.clockIn(), request.clockOut(), request.breakMinutes()));
        return AttendanceResponse.from(saved);
    }

    @Transactional
    public void remove(Long businessId, Long attendanceId) {
        Attendance attendance = attendanceRepository.findByIdAndBusinessId(attendanceId, businessId)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "기록을 찾을 수 없어요"));
        attendanceRepository.delete(attendance);
    }

    // ── 사장님·직원 공통 ──────────────────────────────────

    /**
     * 지금 시각으로 출근 또는 퇴근 — 오늘 기록이 없으면 출근, 근무 중이면 퇴근.
     * 사장님 화면·직원 화면이 같이 쓴다 (규칙은 서버 한 곳에)
     */
    @Transactional
    public String clock(Employee employee) {
        LocalDateTime now = LocalDateTime.now();
        LocalTime time = now.toLocalTime().truncatedTo(ChronoUnit.MINUTES);

        Attendance today = attendanceRepository.findByEmployeeIdAndWorkDate(employee.getId(), now.toLocalDate())
                .orElse(null);
        if (today == null) {
            attendanceRepository.save(new Attendance(employee.getBusinessId(), employee.getId(),
                    now.toLocalDate(), time, null, 0));
            return "IN";
        }
        today.clockOut(time);
        return "OUT";
    }

    // ── 다른 도메인이 쓰는 것 ─────────────────────────────

    public List<Attendance> monthOf(Long employeeId, YearMonth month) {
        return attendanceRepository.findByEmployeeIdAndWorkDateBetween(employeeId, month.atDay(1), month.atEndOfMonth());
    }

    public List<Attendance> between(Long employeeId, LocalDate from, LocalDate to) {
        return attendanceRepository.findByEmployeeIdAndWorkDateBetween(employeeId, from, to);
    }

    public List<Attendance> businessBetween(Long businessId, LocalDate from, LocalDate to) {
        return attendanceRepository.findByBusinessIdAndWorkDateBetween(businessId, from, to);
    }

    @Transactional
    public void deleteAllOf(Long employeeId) {
        attendanceRepository.deleteAllByEmployeeId(employeeId);
    }
}
