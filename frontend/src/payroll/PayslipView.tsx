// 임금명세서 한 장 — 사장님 화면(발송 전 미리보기)과 직원 화면(받은 명세서)이 같이 쓴다.
//   근로기준법 제48조②: 임금 구성항목 · 계산방법 · 공제내역을 적어야 한다.
import { hours, won } from "../common/format";
import type { BusinessSize } from "../business/types";
import type { PayrollRow } from "./types";

type Props = { row: PayrollRow; month: string; payday: number; size: BusinessSize };

export function PayslipView({ row, month, payday, size }: Props) {
  const { employee: e, payroll: p } = row;
  const hourly = e.payType === "HOURLY";

  return (
    <div className="paper">
      <h4>임금명세서</h4>
      <dl>
        <dt>성명</dt><dd>{e.name}</dd>
        <dt>귀속월 / 지급일</dt><dd>{month} / 다음 달 {payday}일</dd>
        <dt>근로일수</dt>
        <dd>{p.days}일 (총 {hours(p.workedMinutes)}시간, 연장 {hours(p.overtimeMinutes)}시간, 야간 {hours(p.nightMinutes)}시간)</dd>
        <dt>통상시급</dt><dd>{won(p.hourlyRate)}{hourly ? "" : " (월급 ÷ 209)"}</dd>
      </dl>
      <table>
        <thead><tr><th>지급 항목</th><th>계산 방법</th><th className="num">금액</th></tr></thead>
        <tbody>
          <tr><td>기본급</td><td>{hourly ? `${hours(p.workedMinutes)}시간 × ${won(p.hourlyRate)}` : "월 고정급"}</td><td className="num">{won(p.basePay)}</td></tr>
          <tr><td>주휴수당</td><td>{hourly ? "주 15시간 이상 주마다 (근로시간/40×8)시간" : "월급에 포함"}</td><td className="num">{won(p.weeklyHolidayPay)}</td></tr>
          <tr><td>연장·야간수당</td><td>{size === "OVER_5" ? "가산 50% 적용" : "5인 미만: 가산 없음"}</td><td className="num">{won(p.extraPay)}</td></tr>
          <tr><td colSpan={2}><strong>지급 합계</strong></td><td className="num"><strong>{won(p.gross)}</strong></td></tr>
        </tbody>
      </table>
      <table>
        <thead><tr><th>공제 항목</th><th className="num">금액</th></tr></thead>
        <tbody>
          <tr><td>국민연금 (4.75%)</td><td className="num">{won(p.pension)}</td></tr>
          <tr><td>건강보험 (3.595%)</td><td className="num">{won(p.health)}</td></tr>
          <tr><td>장기요양 (건보료의 13.14%)</td><td className="num">{won(p.longTermCare)}</td></tr>
          <tr><td>고용보험 (0.9%)</td><td className="num">{won(p.employment)}</td></tr>
          <tr><td>소득세 (간이세액 근사)</td><td className="num">{won(p.incomeTax)}</td></tr>
          <tr><td>지방소득세</td><td className="num">{won(p.localTax)}</td></tr>
          <tr><td><strong>공제 합계</strong></td><td className="num"><strong>{won(p.deductions)}</strong></td></tr>
        </tbody>
      </table>
      <p className="net">실지급액 <strong>{won(p.net)}</strong></p>
    </div>
  );
}
