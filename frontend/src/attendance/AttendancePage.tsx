import { useState, type FormEvent } from "react";
import { today } from "../common/date";
import { hours } from "../common/format";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";
import { findEmployees } from "../employee/employeeApi";
import { dayMinutes } from "../payroll/calc";
import { addAttendance, clock, findAttendance, removeAttendance } from "./attendanceApi";

export function AttendancePage() {
  const toast = useToast();
  const { data: employees } = useLoad(findEmployees);
  const { data: records, reload } = useLoad(findAttendance);
  const [employeeId, setEmployeeId] = useState<number | null>(null);
  const [date, setDate] = useState(today());
  const [clockIn, setClockIn] = useState("09:00");
  const [clockOut, setClockOut] = useState("18:00");
  const [breakMinutes, setBreakMinutes] = useState(60);

  const selectedId = employeeId ?? employees?.[0]?.id;
  const names = Object.fromEntries((employees ?? []).map((e) => [e.id, e.name]));

  const clockNow = async () => {
    if (!selectedId) return;
    try {
      const result = await clock(selectedId);
      reload();
      toast(result === "IN" ? "출근을 기록했어요." : "퇴근을 기록했어요.");
    } catch (e) {
      toast((e as Error).message);
    }
  };

  const add = async (e: FormEvent) => {
    e.preventDefault();
    if (!selectedId) return;
    try {
      await addAttendance({ employeeId: selectedId, date, clockIn, clockOut, breakMinutes });
      reload();
      toast("출퇴근 기록을 추가했어요.");
    } catch (err) {
      toast((err as Error).message);
    }
  };

  const remove = async (id: number) => {
    try {
      await removeAttendance(id);
      reload();
    } catch (err) {
      toast((err as Error).message);
    }
  };

  return (
    <section>
      <div className="row-between">
        <h2>출퇴근 기록</h2>
        <div className="btns">
          <select value={selectedId} onChange={(e) => setEmployeeId(Number(e.target.value))}>
            {employees?.map((e) => <option key={e.id} value={e.id}>{e.name}</option>)}
          </select>
          <button className="primary" onClick={clockNow}>지금 출근 / 퇴근</button>
        </div>
      </div>
      <form className="inline-form" onSubmit={add}>
        <input type="date" value={date} onChange={(e) => setDate(e.target.value)} required />
        <input type="time" value={clockIn} onChange={(e) => setClockIn(e.target.value)} required />
        <input type="time" value={clockOut} onChange={(e) => setClockOut(e.target.value)} required />
        <input type="number" min={0} step={10} value={breakMinutes} onChange={(e) => setBreakMinutes(Number(e.target.value))} title="휴게(분)" />
        <span className="muted">분 휴게</span>
        <button type="submit">기록 추가</button>
      </form>
      <div className="table-wrap">
        <table>
          <thead><tr><th>날짜</th><th>직원</th><th>출근</th><th>퇴근</th><th>휴게</th><th>근로시간</th><th>연장</th><th>야간</th><th></th></tr></thead>
          <tbody>
            {records?.map((r) => {
              const m = dayMinutes(r);
              return (
                <tr key={r.id}>
                  <td>{r.date}</td>
                  <td>{names[r.employeeId] ?? "-"}</td>
                  <td>{r.clockIn}</td>
                  <td>{r.clockOut ?? <span className="pill info">근무 중</span>}</td>
                  <td>{r.breakMinutes}분</td>
                  <td>{r.clockOut ? `${hours(m.worked)}h` : "-"}</td>
                  <td>{m.overtime ? `${hours(m.overtime)}h` : "-"}</td>
                  <td>{m.night ? `${hours(m.night)}h` : "-"}</td>
                  <td><button className="link" onClick={() => remove(r.id)}>삭제</button></td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </section>
  );
}
