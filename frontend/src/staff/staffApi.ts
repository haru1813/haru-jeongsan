// 직원 화면 API.
//   ★어떤 함수도 직원 ID 를 매개변수로 받지 않는다★ — 로그인 정보(세션)에서만 꺼낸다.
//   화면이 ID 를 넘기는 구조면, 주소나 요청의 ID 만 바꿔서 동료 급여를 볼 수 있다 (IDOR).
//   스프링으로 옮길 때도 같은 원칙: @AuthenticationPrincipal 에서 꺼내고 요청 값은 믿지 않는다.
import { clockInOrOut } from "../attendance/attendanceApi";
import { dayMinutes } from "../payroll/calc";
import { payrollOf } from "../payroll/payrollApi";
import type { PayrollRow } from "../payroll/types";
import { addDays, DOW, mondayOf, thisMonth, today } from "../common/date";
import { loadSession } from "../auth/authApi";
import { commit, db, delay, respond } from "../mock/mockDb";
import type { ContractStatus } from "../employee/types";

export type StaffHome = {
  businessName: string;
  name: string;
  contractStatus: ContractStatus;
  today: { clockIn: string; clockOut: string | null } | null;
  week: { date: string; dow: string; minutes: number; working: boolean }[];
  weekMinutes: number;
  payslip: { month: string; sent: boolean };
};

function me() {
  const session = loadSession();
  if (session?.role !== "STAFF") throw new Error("직원으로 로그인해 주세요.");
  const employee = db.employees.find((e) => e.id === session.employeeId);
  if (!employee) throw new Error("직원 정보가 없어요. 사장님께 확인해 주세요.");
  return employee;
}

export async function getMyHome(): Promise<StaffHome> {
  await delay();
  const employee = me();
  const records = db.attendance.filter((r) => r.employeeId === employee.id);
  const todayRecord = records.find((r) => r.date === today());

  const monday = mondayOf(today());
  const week = DOW.map((dow, i) => {
    const date = addDays(monday, i);
    const r = records.find((x) => x.date === date);
    return { date, dow, minutes: r ? dayMinutes(r).worked : 0, working: !!r && !r.clockOut };
  });

  return respond({
    businessName: db.business?.name ?? "",
    name: employee.name,
    contractStatus: employee.contractStatus,
    today: todayRecord ? { clockIn: todayRecord.clockIn, clockOut: todayRecord.clockOut } : null,
    week,
    weekMinutes: week.reduce((sum, d) => sum + d.minutes, 0),
    payslip: { month: thisMonth(), sent: (db.payslipsSent[thisMonth()] ?? []).includes(employee.id) },
  });
}

export async function clockMine(): Promise<"IN" | "OUT"> {
  await delay();
  return clockInOrOut(me().id);
}

export async function signMyContract(): Promise<void> {
  await delay();
  const employee = me();
  if (employee.contractStatus !== "SENT") throw new Error("서명할 계약서가 없어요.");
  employee.contractStatus = "SIGNED";
  commit();
}

/** 발송된 명세서만 볼 수 있다 */
export async function getMyPayslip(month: string): Promise<PayrollRow | null> {
  await delay();
  const row = payrollOf(me(), month);
  return row.sent ? respond(row) : null;
}
