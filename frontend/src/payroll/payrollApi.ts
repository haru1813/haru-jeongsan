import { http, post } from "../api/http";
import type { PayrollRow } from "./types";

/** 계산은 스프링(PayrollCalculator)이 한다 — 발송된 달은 보낸 순간의 금액(스냅샷) */
export function findPayroll(month: string): Promise<PayrollRow[]> {
  return http<PayrollRow[]>(`/api/owner/payroll?month=${month}`);
}

/** 임금명세서 발송 (알림톡은 아직 — 발송 기록 · 금액 스냅샷만 남긴다) */
export async function sendPayslip(employeeId: number, month: string): Promise<void> {
  await post(`/api/owner/payroll/${employeeId}/send?month=${month}`);
}
