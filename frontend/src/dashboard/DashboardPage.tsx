import { Link } from "react-router-dom";
import { shortDate, today } from "../common/date";
import { won } from "../common/format";
import { useLoad } from "../common/useLoad";
import { getDashboard } from "./dashboardApi";
import { LEVEL_LABEL, TodoItem } from "./TodoItem";
import type { TodoLevel } from "./types";

const LEVELS = Object.keys(LEVEL_LABEL) as TodoLevel[];

export function DashboardPage() {
  const { data, error } = useLoad(getDashboard);
  if (error) return <p className="muted">{error}</p>;
  if (!data) return <p className="muted">불러오는 중…</p>;

  return (
    <section>
      <h2>이번 달 한눈에 보기 <span className="muted">{data.month}</span></h2>
      <div className="cards">
        <Link className="card" to="/app/employees"><span className="label">직원 수</span><strong>{data.employeeCount}</strong></Link>
        <Link className="card" to="/app/payroll"><span className="label">예상 인건비 (세전)</span><strong>{won(data.laborCost)}</strong></Link>
        <Link className="card warn" to="/app/contracts"><span className="label">미서명 근로계약서</span><strong>{data.unsignedContracts}</strong></Link>
        <Link className="card" to="/app/payroll"><span className="label">명세서 발송</span><strong>{data.payslipsSent} / {data.employeeCount}</strong></Link>
      </div>

      <div className="dash-grid">
        <div>
          <div className="row-between todo-head">
            <h3>할 일</h3>
            <div className="todo-summary">
              {LEVELS.map((lv) => {
                const count = data.todos.filter((t) => t.level === lv).length;
                return count > 0 && <span key={lv} className={`lv ${lv.toLowerCase()}`}>{LEVEL_LABEL[lv]} {count}</span>;
              })}
            </div>
          </div>
          <ul className="todo">
            {data.todos.length === 0
              ? <li className="done">이번 달 할 일을 모두 끝냈어요 🎉</li>
              : data.todos.map((t, i) => <TodoItem key={i} todo={t} />)}
          </ul>
        </div>

        <aside className="dash-side">
          <div className="panel">
            <div className="row-between"><h3>오늘 출근 현황</h3><span className="muted">{shortDate(today())}</span></div>
            <ul className="docs">
              {data.todayAttendance.map((a) => (
                <li key={a.name}>
                  <span>{a.name}</span>
                  {!a.clockIn ? <span className="muted">기록 없음</span>
                    : !a.clockOut ? <span className="pill info">근무 중 · {a.clockIn}</span>
                    : <span className="pill ok">퇴근 · {a.clockIn}~{a.clockOut}</span>}
                </li>
              ))}
            </ul>
          </div>
          <div className="panel">
            <h3>이번 달 일정</h3>
            <ul className="docs">
              {data.schedule.map((s) => (
                <li key={s.name}>
                  <span>{s.name}<br /><small className="muted">{s.date}</small></span>
                  <span className={`dday ${s.daysLeft <= 3 ? "soon" : ""}`}>{s.daysLeft === 0 ? "D-DAY" : `D-${s.daysLeft}`}</span>
                </li>
              ))}
            </ul>
          </div>
        </aside>
      </div>
    </section>
  );
}
