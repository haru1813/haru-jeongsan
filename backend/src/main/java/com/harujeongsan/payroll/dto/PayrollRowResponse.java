package com.harujeongsan.payroll.dto;

import com.harujeongsan.employee.dto.EmployeeResponse;
import com.harujeongsan.payroll.domain.Payroll;
import java.time.LocalDateTime;

/**
 * 사장님 화면 PayrollRow 와 같은 모양 — sent 면 payroll 은 보낸 순간의 금액.
 * sentAt · viewedAt 은 교부 증빙: "언제 보냈고, 직원이 언제 처음 열었나" (안 보냈으면 둘 다 null)
 */
public record PayrollRowResponse(EmployeeResponse employee, Payroll payroll, boolean sent,
                                 LocalDateTime sentAt, LocalDateTime viewedAt) {
}
