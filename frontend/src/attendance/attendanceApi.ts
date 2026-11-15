import { http, post } from "../api/http";
import type { AttendanceRecord, NewAttendance } from "./types";

/** 최근 기록부터 */
export function findAttendance(limit = 60): Promise<AttendanceRecord[]> {
  return http<AttendanceRecord[]>(`/api/owner/attendance?limit=${limit}`);
}

export function addAttendance(input: NewAttendance): Promise<AttendanceRecord> {
  return post<AttendanceRecord>("/api/owner/attendance", input);
}

export function removeAttendance(id: number): Promise<void> {
  return http<void>(`/api/owner/attendance/${id}`, { method: "DELETE" });
}

/** 지금 시각으로 출근 또는 퇴근 — 오늘 기록이 없으면 출근, 근무 중이면 퇴근 (판단은 서버가) */
export async function clock(employeeId: number): Promise<"IN" | "OUT"> {
  const res = await post<{ result: "IN" | "OUT" }>(`/api/owner/attendance/clock/${employeeId}`);
  return res.result;
}
