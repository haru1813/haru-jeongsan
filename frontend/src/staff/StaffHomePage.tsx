// 직원 화면 — 카톡 링크로 들어온 직원이 보는 모바일 화면. 자기 기록만 보인다.
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { Dialog } from "../common/Dialog";
import { dowOf, shortDate, today } from "../common/date";
import { hours } from "../common/format";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";
import { PayslipView } from "../payroll/PayslipView";
import type { PayrollRow } from "../payroll/types";
import { ContractSignForm } from "../contract/ContractSignForm";
import { ContractView } from "../contract/ContractView";
import type { Contract } from "../contract/types";
import { clockMine, getMyContract, getMyHome, getMyPayslip, signMyContract } from "./staffApi";

const MAX_WEEK_HOURS = 52;

export function StaffHomePage() {
  const toast = useToast();
  const navigate = useNavigate();
  const { logout } = useAuth();
  const { data: home, error, reload } = useLoad(getMyHome);
  const [payslip, setPayslip] = useState<PayrollRow | null>(null);
  const [contract, setContract] = useState<Contract | null>(null);

  if (error) return <p className="screen muted">{error}</p>;
  if (!home) return <p className="screen muted">불러오는 중…</p>;

  // 서버가 거절하면(이미 퇴근 · 서명할 계약서 없음 등) 문구를 토스트로
  const run = (action: () => Promise<void>) => action().catch((e: Error) => toast(e.message));

  const clockNow = () => run(async () => {
    const result = await clockMine();
    reload();
    toast(result === "IN" ? "출근을 기록했어요." : "퇴근을 기록했어요. 오늘도 수고했어요.");
  });

  const openContract = () => run(async () => setContract(await getMyContract()));

  const sign = (signedName: string, agreed: boolean) => run(async () => {
    await signMyContract(signedName, agreed);
    setContract(await getMyContract()); // 서명 칸이 서명 완료본으로 바뀐다
    reload();
    toast("근로계약서에 서명했어요.");
  });

  const openPayslip = () => run(async () => setPayslip(await getMyPayslip(home.payslip.month)));

  const weekHours = home.weekMinutes / 60;
  const barClass = weekHours > MAX_WEEK_HOURS ? "over" : weekHours > 40 ? "extra" : "";

  return (
    <div className="staff">
      <div className="phone">
        <div className="phone-head row-between">
          <div>
            <small>{home.businessName}</small>
            <strong>{home.name}님, 안녕하세요</strong>
          </div>
          <button className="link" onClick={async () => { await logout(); navigate("/"); }}>로그아웃</button>
        </div>

        <div className="m-card">
          <div className="row-between"><strong>오늘 근무</strong><span className="muted">{shortDate(today())} ({dowOf(today())})</span></div>
          <p className="m-status">
            {!home.today ? "아직 출근 전이에요."
              : !home.today.clockOut ? <><span className="pill info">근무 중</span> {home.today.clockIn} 출근</>
              : <><span className="pill ok">퇴근 완료</span> {home.today.clockIn} ~ {home.today.clockOut}</>}
          </p>
          <button className="primary big" onClick={clockNow} disabled={!!home.today?.clockOut}>
            {!home.today ? "출근하기" : !home.today.clockOut ? "퇴근하기" : "오늘 근무 끝"}
          </button>
        </div>

        <div className="m-card">
          <strong>이번 주 근무</strong>
          <ol className="week">
            {home.week.map((d) => (
              <li key={d.date} className={d.date === today() ? "today" : ""}>
                <span>{d.dow}</span>
                <strong>{d.working ? "근무중" : d.minutes ? `${hours(d.minutes)}h` : "-"}</strong>
              </li>
            ))}
          </ol>
          <div className="hours-bar">
            <span className={barClass} style={{ width: `${Math.min(weekHours / MAX_WEEK_HOURS, 1) * 100}%` }} />
            <i className="tick" style={{ left: `${(40 / MAX_WEEK_HOURS) * 100}%` }} />
          </div>
          <div className="row-between muted small"><span>이번 주 {weekHours.toFixed(1)}시간</span><span>소정 40h · 상한 52h</span></div>
        </div>

        <div className="m-card">
          <strong>내 서류</strong>
          <ul className="docs">
            <li>
              <span>근로계약서</span>
              {home.contractStatus === "SIGNED" ? <button className="link" onClick={openContract}>보기</button>
                : home.contractStatus === "SENT" ? <button className="link" onClick={openContract}>확인하고 서명하기</button>
                : <span className="pill warn">작성 전</span>}
            </li>
            <li>
              <span>{home.payslip.month} 임금명세서</span>
              {home.payslip.sent ? <button className="link" onClick={openPayslip}>보기</button> : <span className="muted">발송 전</span>}
            </li>
          </ul>
        </div>
      </div>

      <Dialog open={!!contract} onClose={() => setContract(null)}>
        {contract && (contract.terms ? (
          <>
            <ContractView terms={contract.terms} signature={contract} />
            {contract.status === "SENT" && <ContractSignForm onSign={sign} />}
            <div className="btns end"><button onClick={() => setContract(null)}>닫기</button></div>
          </>
        ) : (
          <>
            <p className="muted">내용이 없는 예전 계약서예요. 사장님께 다시 보내달라고 해주세요.</p>
            <div className="btns end"><button onClick={() => setContract(null)}>닫기</button></div>
          </>
        ))}
      </Dialog>

      <Dialog open={!!payslip} onClose={() => setPayslip(null)}>
        {payslip && (
          <>
            <PayslipView row={payslip} month={home.payslip.month} payday={home.payday} size={home.size} />
            <div className="btns end"><button onClick={() => setPayslip(null)}>닫기</button></div>
          </>
        )}
      </Dialog>
    </div>
  );
}
