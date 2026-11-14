package com.harujeongsan.staff.controller;

import com.harujeongsan.attendance.dto.ClockResponse;
import com.harujeongsan.global.security.LoginUser;
import com.harujeongsan.payroll.dto.PayrollRowResponse;
import com.harujeongsan.staff.dto.StaffHomeResponse;
import com.harujeongsan.staff.service.StaffService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 직원 화면 — 주소 어디에도 직원 ID 가 없다. "나" 는 토큰이 정한다 */
@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffController {

    private final StaffService staffService;

    @GetMapping("/home")
    public StaffHomeResponse home(@AuthenticationPrincipal LoginUser me) {
        return staffService.home(me.id());
    }

    @PostMapping("/clock")
    public ClockResponse clock(@AuthenticationPrincipal LoginUser me) {
        return new ClockResponse(staffService.clock(me.id()));
    }

    @PostMapping("/contract/sign")
    public ResponseEntity<Void> signContract(@AuthenticationPrincipal LoginUser me) {
        staffService.signContract(me.id());
        return ResponseEntity.noContent().build();
    }

    /** GET /api/staff/payslips/2026-11 — 보낸 명세서만, 처음 열면 열람 시각 기록 */
    @GetMapping("/payslips/{month}")
    public PayrollRowResponse payslip(@AuthenticationPrincipal LoginUser me, @PathVariable String month) {
        return staffService.payslip(me.id(), month);
    }
}
