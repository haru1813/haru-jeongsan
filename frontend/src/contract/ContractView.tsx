// 근로계약서 종이 — 사장님 미리보기 · 문자 링크 · 직원 화면이 같이 쓴다.
//   서명 칸에는 서버가 남긴 서명 이름 · 시각을 그대로 보여준다.
import { dateTime } from "../common/date";
import { won } from "../common/format";
import type { ContractTerms } from "./types";

type Signature = { sentAt: string | null; signedAt: string | null; signedName: string | null; termsHash: string | null };

export function ContractView({ terms, signature }: { terms: ContractTerms; signature?: Signature }) {
  return (
    <div className="paper">
      <h4>표준근로계약서</h4>
      <dl>
        <dt>사업주</dt><dd>{terms.businessName}</dd>
        <dt>근로자</dt><dd>{terms.employeeName}</dd>
        <dt>근로개시일</dt><dd>{terms.startDate}부터 (기간의 정함이 없음)</dd>
        <dt>근무 장소</dt><dd>{terms.workplace}</dd>
        <dt>업무 내용</dt><dd>{terms.duty}</dd>
        <dt>소정근로시간</dt>
        <dd>{terms.startTime} ~ {terms.endTime} (하루 {terms.workHours}시간, 휴게 {terms.breakMinutes}분)</dd>
        <dt>근무일 / 휴일</dt><dd>주 {terms.workDays}일 근무, 주휴일 매주 {terms.weeklyHoliday}요일</dd>
        <dt>임금</dt>
        <dd>{terms.payType === "HOURLY"
          ? `시급 ${won(terms.wage)} (주 15시간 이상 근무 시 주휴수당 별도)`
          : `월 ${won(terms.wage)} (주휴수당 포함)`}</dd>
        <dt>지급일 / 방법</dt><dd>매월 {terms.payday}일, 근로자 명의 계좌 입금</dd>
        <dt>연차유급휴가</dt>
        <dd>{terms.businessSize === "UNDER_5"
          ? "상시 근로자 5인 미만 사업장으로 법정 연차 규정 적용 제외 (근로기준법 제11조)"
          : "근로기준법에서 정하는 바에 따라 부여"}</dd>
        <dt>사회보험</dt>
        <dd>{terms.insured ? "고용 · 산재 · 국민연금 · 건강보험 적용" : "고용 · 산재보험 적용 (그 외 가입 요건 충족 시 적용)"}</dd>
        <dt>계약서 교부</dt><dd>서명과 동시에 근로자가 이 계약서를 언제든 열람할 수 있도록 교부함</dd>
      </dl>
      <div className="sign">
        <span>사업주: {terms.businessName}{signature?.sentAt ? ` (발송 ${dateTime(signature.sentAt)})` : ""}</span>
        <span>근로자: {signature?.signedAt ? `${signature.signedName} ✍️ 전자서명 ${dateTime(signature.signedAt)}` : `${terms.employeeName} (서명 전)`}</span>
      </div>
      {signature?.termsHash && <p className="muted small">문서 지문 {signature.termsHash.slice(0, 16)}…</p>}
    </div>
  );
}
