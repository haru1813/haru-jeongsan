package com.harujeongsan.attendance.controller;

import com.harujeongsan.attendance.dto.AttendanceRequest;
import com.harujeongsan.attendance.dto.AttendanceResponse;
import com.harujeongsan.attendance.dto.ClockResponse;
import com.harujeongsan.attendance.service.AttendanceService;
import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.employee.service.EmployeeService;
import com.harujeongsan.global.security.LoginUser;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owner/attendance")
@RequiredArgsConstructor
public class OwnerAttendanceController {

    private final BusinessService businessService;
    private final EmployeeService employeeService;
    private final AttendanceService attendanceService;

    /** 최근 기록부터 — ?limit=60 (최대 200) */
    @GetMapping
    public List<AttendanceResponse> recent(@AuthenticationPrincipal LoginUser user,
                                           @RequestParam(defaultValue = "60") int limit) {
        return attendanceService.recent(businessService.approvedOf(user.id()).getId(), limit);
    }

    @PostMapping
    public ResponseEntity<AttendanceResponse> add(@AuthenticationPrincipal LoginUser user,
                                                  @Valid @RequestBody AttendanceRequest request) {
        Long businessId = businessService.approvedOf(user.id()).getId();
        return ResponseEntity.status(HttpStatus.CREATED).body(attendanceService.add(businessId, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@AuthenticationPrincipal LoginUser user, @PathVariable Long id) {
        attendanceService.remove(businessService.approvedOf(user.id()).getId(), id);
        return ResponseEntity.noContent().build();
    }

    /** 사장님이 직원 대신 지금 시각으로 출근·퇴근 */
    @PostMapping("/clock/{employeeId}")
    public ClockResponse clock(@AuthenticationPrincipal LoginUser user, @PathVariable Long employeeId) {
        Long businessId = businessService.approvedOf(user.id()).getId();
        return new ClockResponse(attendanceService.clock(employeeService.getOwned(businessId, employeeId)));
    }
}
