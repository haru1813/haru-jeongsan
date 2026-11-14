import { nowTime, today } from "../common/date";
import { commit, db, delay, respond, uid } from "../mock/mockDb";
import type { AttendanceRecord, NewAttendance } from "./types";

/** 최근 기록부터 */
export async function findAttendance(limit = 60): Promise<AttendanceRecord[]> {
  await delay();
  return respond([...db.attendance].sort((a, b) => b.date.localeCompare(a.date)).slice(0, limit));
}

export async function addAttendance(input: NewAttendance): Promise<void> {
  await delay();
  db.attendance = [...db.attendance, { ...input, id: uid() }];
  commit();
}

export async function removeAttendance(id: string): Promise<void> {
  await delay();
  db.attendance = db.attendance.filter((r) => r.id !== id);
  commit();
}

/**
 * 지금 시각으로 출근 또는 퇴근 — 오늘 기록이 없으면 출근, 근무 중이면 퇴근.
 *   사장님 화면 · 직원 화면이 같이 쓴다 (서버 규칙은 한 곳에)
 */
export function clockInOrOut(employeeId: string): "IN" | "OUT" {
  const record = db.attendance.find((r) => r.employeeId === employeeId && r.date === today());
  if (!record) {
    db.attendance = [...db.attendance, { id: uid(), employeeId, date: today(), clockIn: nowTime(), clockOut: null, breakMinutes: 0 }];
    commit();
    return "IN";
  }
  if (record.clockOut) throw new Error("오늘은 이미 퇴근했어요.");
  record.clockOut = nowTime();
  commit();
  return "OUT";
}

export async function clock(employeeId: string): Promise<"IN" | "OUT"> {
  await delay();
  return clockInOrOut(employeeId);
}
