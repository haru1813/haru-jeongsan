// 근로계약서 — 직원을 고르면 표준근로계약서 항목을 채워서 미리 보여준다.
import { useState } from "react";
import { getBusiness } from "../business/businessApi";
import { won } from "../common/format";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";
import { findEmployees } from "../employee/employeeApi";
import type { Employee } from "../employee/types";
import { requestSignature, simulateSigned } from "./contractApi";

const STATUS_MESSAGE = {
  NONE: "아직 서명을 요청하지 않았어요.",
  SENT: "카톡으로 서명 요청을 보냈어요. 서명을 기다리는 중이에요.",
  SIGNED: "✅ 서명이 완료돼서 계약서가 보관됐어요. 근로자에게도 사본이 전달됐어요.",
};

/** 근무 8시간 이상 휴게 60분, 4시간 이상 30분 (근로기준법 제54조) */
const breakMinutesOf = (workHours: number) => (workHours >= 8 ? 60 : workHours >= 4 ? 30 : 0);

const timeAfter = (startHour: number, hours: number) => {
  const h = startHour + hours;
  return `${String(Math.floor(h)).padStart(2, "0")}:${h % 1 ? "30" : "00"}`;
};

export function ContractsPage() {
  const toast = useToast();
  const { data: employees, reload } = useLoad(findEmployees);
  const { data: business } = useLoad(getBusiness);
  const [selectedId, setSelectedId] = useState("");
  const [place, setPlace] = useState("본점");
  const [duty, setDuty] = useState("매장 운영 및 고객 응대");

  const employee = employees?.find((e) => e.id === selectedId) ?? employees?.[0];
  if (!employees || !business) return <p className="muted">불러오는 중…</p>;

  const send = async (e: Employee) => {
    await requestSignature(e.id);
    reload();
    toast(`${e.name}님(${e.phone})에게 알림톡으로 서명 링크를 보냈어요. (데모)`);
  };

  const signed = async (e: Employee) => {
    await simulateSigned(e.id);
    reload();
    toast(`${e.name}님이 서명했어요. 계약서 사본이 자동으로 전달됐어요. (데모)`);
  };

  return (
    <section>
      <h2>근로계약서</h2>
      <p className="muted">직원을 고르면 표준근로계약서 항목이 자동으로 채워져요. 카톡으로 서명을 요청할 수 있어요.</p>
      {!employee ? <p className="muted">직원을 먼저 추가해 주세요.</p> : (
        <div className="split">
          <div className="panel">
            <label>직원 선택
              <select value={employee.id} onChange={(e) => setSelectedId(e.target.value)}>
                {employees.map((e) => <option key={e.id} value={e.id}>{e.name}</option>)}
              </select>
            </label>
            <label>근무 장소 <input value={place} onChange={(e) => setPlace(e.target.value)} /></label>
            <label>업무 내용 <input value={duty} onChange={(e) => setDuty(e.target.value)} /></label>
            <div className="btns">
              <button className="primary" onClick={() => send(employee)}>카톡으로 서명 요청</button>
              <button onClick={() => signed(employee)}>(데모) 직원이 서명함</button>
            </div>
            <p className="status">{STATUS_MESSAGE[employee.contractStatus]}</p>
          </div>

          <div className="paper">
            <h4>표준근로계약서</h4>
            <dl>
              <dt>사업주</dt><dd>{business.name}</dd>
              <dt>근로자</dt><dd>{employee.name} ({employee.phone})</dd>
              <dt>계약 기간</dt><dd>{employee.joinedOn}부터 (기간의 정함이 없음)</dd>
              <dt>근무 장소</dt><dd>{place}</dd>
              <dt>업무 내용</dt><dd>{duty}</dd>
              <dt>소정근로시간</dt>
              <dd>09:00 ~ {timeAfter(9, employee.workHours + breakMinutesOf(employee.workHours) / 60)} (휴게 {breakMinutesOf(employee.workHours)}분)</dd>
              <dt>근무일 / 휴일</dt><dd>주 {employee.workDays}일 근무, 주휴일 매주 일요일</dd>
              <dt>임금</dt>
              <dd>{employee.payType === "HOURLY" ? `시급 ${won(employee.wage)} (주 15시간 이상 시 주휴수당 별도)` : `월 ${won(employee.wage)} (주휴수당 포함)`}</dd>
              <dt>지급일 / 방법</dt><dd>매월 {business.payday}일, 근로자 명의 계좌 입금</dd>
              <dt>연차유급휴가</dt><dd>근로기준법에서 정하는 바에 따름</dd>
              <dt>사회보험</dt><dd>{employee.insured ? "고용 · 산재 · 국민연금 · 건강보험 적용" : "고용 · 산재보험 적용 (그 외 가입 요건 충족 시 적용)"}</dd>
              <dt>계약서 교부</dt><dd>계약 체결과 동시에 근로자에게 교부함</dd>
            </dl>
            <div className="sign">
              <span>사업주: {business.name} (서명)</span>
              <span>근로자: {employee.name} {employee.contractStatus === "SIGNED" ? "✍️ 서명 완료" : "(서명)"}</span>
            </div>
          </div>
        </div>
      )}
    </section>
  );
}
