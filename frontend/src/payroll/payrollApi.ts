import { commit, db, delay, respond } from "../mock/mockDb";
import type { Employee } from "../employee/types";
import { calcPayroll } from "./calc";
import type { PayrollRow } from "./types";

/** 한 직원의 그 달 급여 — 대시보드 · 직원 화면도 같은 계산을 쓴다 */
export function payrollOf(employee: Employee, month: string): PayrollRow {
  const records = db.attendance.filter((r) => r.employeeId === employee.id && r.date.startsWith(month));
  return {
    employee,
    payroll: calcPayroll(employee, records, db.business?.size ?? "UNDER_5"),
    sent: (db.payslipsSent[month] ?? []).includes(employee.id),
  };
}

export async function findPayroll(month: string): Promise<PayrollRow[]> {
  await delay();
  return respond(db.employees.map((e) => payrollOf(e, month)));
}

/** 임금명세서 알림톡 발송 (데모: 발송 기록만 남긴다) */
export async function sendPayslip(employeeId: string, month: string): Promise<void> {
  await delay();
  const sent = db.payslipsSent[month] ?? [];
  if (!sent.includes(employeeId)) db.payslipsSent[month] = [...sent, employeeId];
  commit();
}
