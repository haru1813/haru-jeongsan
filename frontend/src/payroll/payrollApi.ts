import { http, post } from "../api/http";
import type { PayrollRow, PublicPayslip } from "./types";

/** 계산은 스프링(PayrollCalculator)이 한다 — 발송된 달은 보낸 순간의 금액(스냅샷) */
export function findPayroll(month: string): Promise<PayrollRow[]> {
  return http<PayrollRow[]>(`/api/owner/payroll?month=${month}`);
}

/** 임금명세서 발송 — 금액 스냅샷을 남기고 직원 휴대폰으로 링크를 보낸다 (지금은 문자 흉내 = 서버 로그) */
export async function sendPayslip(employeeId: number, month: string): Promise<void> {
  await post(`/api/owner/payroll/${employeeId}/send?month=${month}`);
}

/** 링크 다시 보내기 — 금액은 그대로, 링크만 새로 (예전 링크는 못 쓰게 된다) */
export async function resendPayslip(employeeId: number, month: string): Promise<void> {
  await post(`/api/owner/payroll/${employeeId}/resend?month=${month}`);
}

/** 문자 링크로 열기 — 로그인 필요 없음. 처음 열면 서버가 열람 시각을 남긴다 */
export function openPayslipLink(token: string): Promise<PublicPayslip> {
  return http<PublicPayslip>(`/api/public/payslips/${encodeURIComponent(token)}`);
}
