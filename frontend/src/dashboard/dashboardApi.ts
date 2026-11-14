// 대시보드. ★할 일 판단(법 위반 · 의무)은 서버 쪽 규칙이다★ — 화면은 받은 목록을 그리기만 한다.
//   규칙이 화면에 있으면 앱 · 웹 · 알림톡이 각자 다르게 판단하게 된다.
import { thisMonth, today } from "../common/date";
import { won } from "../common/format";
import { db, delay, respond } from "../mock/mockDb";
import { hourlyRate } from "../payroll/calc";
import { payrollOf } from "../payroll/payrollApi";
import type { Dashboard, ScheduleItem, Todo, TodoLevel } from "./types";

const ORDER: TodoLevel[] = ["VIOLATION", "DUTY", "PENDING", "TASK"];

function buildTodos(month: string): Todo[] {
  const minWage = db.business?.minWage ?? 0;
  const sent = db.payslipsSent[month] ?? [];
  const todos: Todo[] = [];

  for (const e of db.employees) {
    if (hourlyRate(e) < minWage) {
      todos.push({ level: "VIOLATION", text: `${e.name}: 시급 ${won(hourlyRate(e))} — 최저임금(${won(minWage)}) 미달`, law: "최저임금법 제6조", link: "/app/employees" });
    }
    if (e.contractStatus === "NONE") {
      todos.push({ level: "DUTY", text: `${e.name} 근로계약서 미작성`, law: "근로기준법 제17조 · 서면 교부 의무", link: "/app/contracts" });
    }
    const monthlyHours = (e.workDays * e.workHours * 52) / 12;
    if (!e.insured && monthlyHours >= 60) {
      todos.push({ level: "DUTY", text: `${e.name}: 월 약 ${Math.round(monthlyHours)}시간 근무 — 4대보험 가입 대상인지 확인`, law: "월 60시간 이상 시 가입 대상", link: "/app/employees" });
    }
    if (e.contractStatus === "SENT") {
      todos.push({ level: "PENDING", text: `${e.name} 근로계약서 서명 대기 중`, link: "/app/contracts" });
    }
    if (!sent.includes(e.id)) {
      todos.push({ level: "TASK", text: `${e.name} ${month} 임금명세서 미발송`, law: "근로기준법 제48조②", link: "/app/payroll" });
    }
  }
  return todos.sort((a, b) => ORDER.indexOf(a.level) - ORDER.indexOf(b.level));
}

/** 매월 day 일까지 남은 날 (지났으면 다음 달) */
function untilDay(name: string, day: number): ScheduleItem {
  const now = new Date();
  now.setHours(0, 0, 0, 0);
  const target = new Date(now.getFullYear(), now.getMonth(), day);
  if (target < now) target.setMonth(target.getMonth() + 1);
  return {
    name,
    date: `${target.getMonth() + 1}/${target.getDate()}`,
    daysLeft: Math.round((target.getTime() - now.getTime()) / 86_400_000),
  };
}

export async function getDashboard(): Promise<Dashboard> {
  await delay();
  const month = thisMonth();
  const rows = db.employees.map((e) => payrollOf(e, month));

  return respond({
    month,
    employeeCount: db.employees.length,
    laborCost: rows.reduce((sum, r) => sum + r.payroll.gross, 0),
    unsignedContracts: db.employees.filter((e) => e.contractStatus !== "SIGNED").length,
    payslipsSent: rows.filter((r) => r.sent).length,
    todos: buildTodos(month),
    todayAttendance: db.employees.map((e) => {
      const r = db.attendance.find((x) => x.employeeId === e.id && x.date === today());
      return { name: e.name, clockIn: r?.clockIn ?? null, clockOut: r?.clockOut ?? null };
    }),
    schedule: [
      untilDay("급여 지급 · 명세서 교부", db.business?.payday ?? 10),
      untilDay("원천세 신고 · 납부", 10),
      untilDay("4대보험료 납부", 10),
    ],
  });
}
