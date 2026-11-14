package com.harujeongsan.payroll.domain;

/** 한 직원의 한 달 급여 계산 결과 — 사장님 화면 frontend/src/payroll/types.ts 의 Payroll 과 같은 모양 */
public record Payroll(
        int days,
        int workedMinutes,
        int overtimeMinutes,
        int nightMinutes,
        double hourlyRate,

        int basePay,
        int weeklyHolidayPay,   // 주휴수당
        int extraPay,           // 연장·야간
        int gross,              // 지급 합계

        int pension,
        int health,
        int longTermCare,
        int employment,
        int incomeTax,
        int localTax,
        int deductions,         // 공제 합계

        int net                 // 실지급액
) {
}
