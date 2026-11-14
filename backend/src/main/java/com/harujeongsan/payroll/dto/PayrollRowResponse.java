package com.harujeongsan.payroll.dto;

import com.harujeongsan.employee.dto.EmployeeResponse;
import com.harujeongsan.payroll.domain.Payroll;

/** 사장님 화면 PayrollRow 와 같은 모양 — sent 면 payroll 은 보낸 순간의 금액 */
public record PayrollRowResponse(EmployeeResponse employee, Payroll payroll, boolean sent) {
}
