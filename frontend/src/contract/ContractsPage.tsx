// 근로계약서 — 직원을 고르고 몇 칸만 채우면 표준근로계약서가 만들어진다.
//   보내는 순간 서버가 내용을 얼리고(스냅샷 + 해시) 직원 휴대폰으로 서명 링크를 보낸다.
//   미리보기는 화면에서 계산하지만, ★실제로 저장되는 내용은 서버가 다시 만든다★ (ContractTerms.draft)
import { useState } from "react";
import { getBusiness } from "../business/businessApi";
import type { Business } from "../business/types";
import { DOW, dateTime } from "../common/date";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";
import { findEmployees } from "../employee/employeeApi";
import type { Employee } from "../employee/types";
import { getContract, sendContract } from "./contractApi";
import { ContractView } from "./ContractView";
import type { Contract, ContractForm, ContractTerms } from "./types";

/** 근로기준법 제54조 — 4시간이면 30분, 8시간이면 1시간 이상 (서버 ContractTerms.minBreakMinutes 와 같은 규칙) */
const minBreakOf = (workHours: number) => (workHours >= 8 ? 60 : workHours >= 4 ? 30 : 0);

/** "09:00" + 분 → "18:00" (자정을 넘기면 다음 날 시각) */
const addMinutes = (time: string, minutes: number) => {
  const [h, m] = time.split(":").map(Number);
  const total = (h * 60 + m + minutes) % (24 * 60);
  return `${String(Math.floor(total / 60)).padStart(2, "0")}:${String(total % 60).padStart(2, "0")}`;
};

const preview = (business: Business, e: Employee, f: ContractForm): ContractTerms => ({
  businessName: business.name,
  businessSize: business.size,
  employeeName: e.name,
  startDate: e.joinedOn,
  workplace: f.workplace,
  duty: f.duty,
  workDays: e.workDays,
  workHours: e.workHours,
  startTime: f.startTime,
  endTime: addMinutes(f.startTime, e.workHours * 60 + f.breakMinutes),
  breakMinutes: f.breakMinutes,
  weeklyHoliday: f.weeklyHoliday,
  payType: e.payType,
  wage: e.wage,
  payday: business.payday,
  insured: e.insured,
});

export function ContractsPage() {
  const { data: employees, reload: reloadEmployees } = useLoad(findEmployees);
  const { data: business } = useLoad(getBusiness);
  const [selectedId, setSelectedId] = useState<number | null>(null);

  const employee = employees?.find((e) => e.id === selectedId) ?? employees?.[0];
  // 누구의 계약서인지 같이 들고 있는다 — 직원을 바꾼 직후 이전 직원 계약서로 입력칸이 채워지지 않게
  const { data: loadedContract, reload } = useLoad(
    async () => (employee ? { employeeId: employee.id, contract: await getContract(employee.id) } : null),
    [employee?.id]);
  const ready = !!employee && loadedContract?.employeeId === employee.id;
  const contract = ready ? loadedContract.contract : undefined;

  if (!employees || !business) return <p className="muted">불러오는 중…</p>;

  return (
    <section>
      <h2>근로계약서</h2>
      <p className="muted">직원을 고르고 몇 칸만 채우면 표준근로계약서가 만들어져요. 보내면 직원 휴대폰으로 서명 링크가 가요.</p>
      {!employee ? <p className="muted">직원을 먼저 추가해 주세요.</p> : (
        <>
          <label>직원 선택
            <select value={employee.id} onChange={(e) => setSelectedId(Number(e.target.value))}>
              {employees.map((e) => <option key={e.id} value={e.id}>{e.name}</option>)}
            </select>
          </label>
          {/* key 가 바뀌면 입력칸을 새로 채운다 — 직원을 바꾸거나 새로 보냈을 때 */}
          {ready && (
            <ContractEditor
              key={`${employee.id}-${contract?.sentAt ?? "none"}-${contract?.status ?? ""}`}
              business={business}
              employee={employee}
              contract={contract}
              onSent={() => { reload(); reloadEmployees(); }}
            />
          )}
        </>
      )}
    </section>
  );
}

type EditorProps = { business: Business; employee: Employee; contract?: Contract; onSent: () => void };

function ContractEditor({ business, employee, contract, onSent }: EditorProps) {
  const toast = useToast();
  const saved = contract?.terms;
  const [form, setForm] = useState<ContractForm>({
    workplace: saved?.workplace ?? business.name,
    duty: saved?.duty ?? "",
    startTime: saved?.startTime ?? "09:00",
    breakMinutes: saved?.breakMinutes ?? minBreakOf(employee.workHours),
    weeklyHoliday: saved?.weeklyHoliday ?? "일",
  });
  // 서명 완료본은 "보기" 가 기본, 변경 계약서를 쓸 때만 입력칸을 연다
  const [editing, setEditing] = useState(!contract || contract.status === "SENT" || !saved);

  const set = <K extends keyof ContractForm>(key: K, value: ContractForm[K]) => setForm({ ...form, [key]: value });

  const send = async () => {
    try {
      await sendContract(employee.id, form);
      onSent();
      toast(contract?.status === "SENT"
        ? `${employee.name}님에게 고친 계약서를 다시 보냈어요. 예전 링크는 이제 열리지 않아요.`
        : `${employee.name}님에게 계약서 서명 링크를 보냈어요.`);
    } catch (err) {
      toast((err as Error).message);
    }
  };

  const label = !contract ? "계약서 보내기" : contract.status === "SENT" ? "고쳐서 다시 보내기" : "변경 계약서 보내기";

  return (
    <div className="split">
      <div className="panel">
        {editing ? (
          <>
            <label>근무 장소 <input value={form.workplace} onChange={(e) => set("workplace", e.target.value)} /></label>
            <label>업무 내용 <input value={form.duty} onChange={(e) => set("duty", e.target.value)} placeholder="예: 매장 운영 및 고객 응대" /></label>
            <label>시작 시각 <input type="time" value={form.startTime} onChange={(e) => set("startTime", e.target.value)} /></label>
            <label>휴게시간 (분, 최소 {minBreakOf(employee.workHours)}분)
              <input type="number" min={0} step={10} value={form.breakMinutes} onChange={(e) => set("breakMinutes", Number(e.target.value))} />
            </label>
            <label>주휴일
              <select value={form.weeklyHoliday} onChange={(e) => set("weeklyHoliday", e.target.value)}>
                {DOW.map((d) => <option key={d} value={d}>{d}요일</option>)}
              </select>
            </label>
            <p className="muted small">시급 · 근무일 · 근무시간 · 입사일은 직원 정보에서 가져와요.</p>
            <div className="btns">
              <button className="primary" onClick={send}>{label}</button>
              {contract?.status === "SIGNED" && saved && <button onClick={() => setEditing(false)}>취소</button>}
            </div>
          </>
        ) : (
          <div className="btns"><button onClick={() => setEditing(true)}>변경 계약서 작성</button></div>
        )}
        <p className="status"><Status contract={contract} /></p>
      </div>

      {editing
        ? <ContractView terms={preview(business, employee, form)} />
        : <ContractView terms={saved!} signature={contract} />}
    </div>
  );
}

function Status({ contract }: { contract?: Contract }) {
  if (!contract) return <>아직 보내지 않았어요.</>;
  if (!contract.terms) return <>내용이 저장되지 않은 예전 계약서예요. 다시 보내 주세요.</>;
  if (contract.status === "SENT") {
    return <>{dateTime(contract.sentAt)} 발송 · {contract.viewedAt ? `${dateTime(contract.viewedAt)} 직원 열람` : "아직 열어보지 않았어요"} — 서명을 기다리는 중</>;
  }
  return <>✅ {dateTime(contract.signedAt!)} {contract.signedName}님 서명 완료. 직원은 받은 링크와 직원 화면에서 이 계약서를 볼 수 있어요.</>;
}
