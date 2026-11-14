import type { Employee } from "../employee/types";

/** 한 직원의 한 달 급여 계산 결과 */
export type Payroll = {
  days: number;
  workedMinutes: number;
  overtimeMinutes: number;
  nightMinutes: number;
  hourlyRate: number;

  basePay: number;
  weeklyHolidayPay: number;  // 주휴수당
  extraPay: number;          // 연장 · 야간
  gross: number;             // 지급 합계

  pension: number;
  health: number;
  longTermCare: number;
  employment: number;
  incomeTax: number;
  localTax: number;
  deductions: number;        // 공제 합계

  net: number;               // 실지급액
};

export type PayrollRow = {
  employee: Employee;
  payroll: Payroll;
  sent: boolean;   // 이번 달 명세서 발송 여부
};
