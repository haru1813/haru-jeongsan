import { useState } from "react";
import { getBusiness } from "../business/businessApi";
import { Dialog } from "../common/Dialog";
import { thisMonth } from "../common/date";
import { hours, won } from "../common/format";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";
import { findPayroll, sendPayslip } from "./payrollApi";
import { PayslipView } from "./PayslipView";

export function PayrollPage() {
  const toast = useToast();
  const [month, setMonth] = useState(thisMonth());
  const { data: rows, reload } = useLoad(() => findPayroll(month), [month]);
  const { data: business } = useLoad(getBusiness);
  const [openId, setOpenId] = useState<number | null>(null);

  const opened = rows?.find((r) => r.employee.id === openId);

  const send = async () => {
    if (!opened) return;
    try {
      await sendPayslip(opened.employee.id, month);
      setOpenId(null);
      reload();
      toast(`${opened.employee.name}님에게 ${month} 임금명세서를 보냈어요. 직원 화면에서 볼 수 있어요.`);
    } catch (err) {
      toast((err as Error).message);
    }
  };

  return (
    <section>
      <div className="row-between">
        <h2>급여 계산 · 명세서</h2>
        <input type="month" value={month} onChange={(e) => setMonth(e.target.value)} />
      </div>
      <div className="table-wrap">
        <table>
          <thead><tr><th>직원</th><th>기본급</th><th>주휴수당</th><th>연장·야간</th><th>지급 합계</th><th>공제 합계</th><th>실지급액</th><th>명세서</th></tr></thead>
          <tbody>
            {rows?.map(({ employee: e, payroll: p, sent }) => (
              <tr key={e.id}>
                <td><strong>{e.name}</strong><br /><span className="muted">{p.days}일 · {hours(p.workedMinutes)}시간</span></td>
                <td>{won(p.basePay)}</td>
                <td>{won(p.weeklyHolidayPay)}</td>
                <td>{won(p.extraPay)}</td>
                <td><strong>{won(p.gross)}</strong></td>
                <td>{won(p.deductions)}</td>
                <td><strong>{won(p.net)}</strong></td>
                <td>
                  <button className="link" onClick={() => setOpenId(e.id)}>보기</button>
                  {sent && <span className="pill ok">발송됨</span>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <p className="hint">※ 4대보험은 2026년 근로자 부담률(국민연금 4.75%, 건강 3.595%, 장기요양 건강보험료의 13.14%, 고용 0.9%) 기준. 소득세는 간이세액 근사치예요.</p>

      <Dialog open={!!opened} onClose={() => setOpenId(null)}>
        {opened && business && (
          <>
            <PayslipView row={opened} month={month} payday={business.payday} size={business.size} />
            <div className="btns end">
              <button onClick={() => setOpenId(null)}>닫기</button>
              {!opened.sent && <button className="primary" onClick={send}>명세서 보내기</button>}
            </div>
          </>
        )}
      </Dialog>
    </section>
  );
}
