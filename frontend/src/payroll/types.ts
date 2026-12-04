import type { BusinessSize } from "../business/types";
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
  sent: boolean;            // 이번 달 명세서 발송 여부
  sentAt: string | null;    // 보낸 시각 (교부 증빙)
  viewedAt: string | null;  // 직원이 처음 연 시각 — null 이면 아직 안 열어봄
};

/** 문자 링크로 연 명세서 — 로그인 없이 보는 화면이라 명세서에 필요한 것만 온다 */
export type PublicPayslip = {
  businessName: string;
  payday: number;
  size: BusinessSize;
  month: string;
  row: PayrollRow;
};
