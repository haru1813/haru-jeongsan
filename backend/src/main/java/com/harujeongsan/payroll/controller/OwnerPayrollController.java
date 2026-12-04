package com.harujeongsan.payroll.controller;

import com.harujeongsan.business.domain.Business;
import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.global.security.LoginUser;
import com.harujeongsan.payroll.dto.PayrollRowResponse;
import com.harujeongsan.payroll.service.PayrollService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owner/payroll")
@RequiredArgsConstructor
public class OwnerPayrollController {

    private final BusinessService businessService;
    private final PayrollService payrollService;

    /** GET /api/owner/payroll?month=2026-11 */
    @GetMapping
    public List<PayrollRowResponse> rows(@AuthenticationPrincipal LoginUser user, @RequestParam String month) {
        return payrollService.rows(businessService.approvedOf(user.id()), month);
    }

    /** POST /api/owner/payroll/3/send?month=2026-11 */
    @PostMapping("/{employeeId}/send")
    public ResponseEntity<Void> send(@AuthenticationPrincipal LoginUser user,
                                     @PathVariable Long employeeId, @RequestParam String month) {
        Business business = businessService.approvedOf(user.id());
        payrollService.send(business, employeeId, month);
        return ResponseEntity.noContent().build();
    }

    /** POST /api/owner/payroll/3/resend?month=2026-11 — 링크만 새로 (금액은 그대로) */
    @PostMapping("/{employeeId}/resend")
    public ResponseEntity<Void> resend(@AuthenticationPrincipal LoginUser user,
                                       @PathVariable Long employeeId, @RequestParam String month) {
        payrollService.resend(businessService.approvedOf(user.id()), employeeId, month);
        return ResponseEntity.noContent().build();
    }
}
