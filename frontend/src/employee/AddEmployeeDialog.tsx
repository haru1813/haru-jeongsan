import { useState, type FormEvent } from "react";
import { Dialog } from "../common/Dialog";
import { today } from "../common/date";
import type { NewEmployee, PayType } from "./types";

type Props = { open: boolean; onClose: () => void; onSubmit: (input: NewEmployee) => Promise<void> };

const empty = (): NewEmployee => ({
  name: "", phone: "", payType: "HOURLY", wage: 0, workDays: 5, workHours: 8, joinedOn: today(), insured: true,
});

export function AddEmployeeDialog({ open, onClose, onSubmit }: Props) {
  const [form, setForm] = useState<NewEmployee>(empty);

  // 입력칸 하나 바꾸는 함수 — 칸마다 onChange 를 따로 만들지 않으려고
  const set = <K extends keyof NewEmployee>(key: K, value: NewEmployee[K]) => setForm((f) => ({ ...f, [key]: value }));

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      await onSubmit({ ...form, name: form.name.trim(), phone: form.phone.trim() });
      setForm(empty()); // 성공했을 때만 비운다 — 서버가 거절하면 고쳐서 다시 보내게
    } catch {
      // 문구는 onSubmit 쪽에서 이미 토스트로 보여줬다
    }
  };

  return (
    <Dialog open={open} onClose={onClose}>
      <form onSubmit={submit}>
        <h3>직원 추가</h3>
        <label>이름 <input value={form.name} onChange={(e) => set("name", e.target.value)} required /></label>
        <label>휴대폰 <input value={form.phone} onChange={(e) => set("phone", e.target.value)} placeholder="010-0000-0000" required /></label>
        <label>고용 형태
          <select value={form.payType} onChange={(e) => set("payType", e.target.value as PayType)}>
            <option value="HOURLY">시급제 (알바 · 파트타임)</option>
            <option value="MONTHLY">월급제</option>
          </select>
        </label>
        <label>{form.payType === "HOURLY" ? "시급" : "월급"} (원)
          <input type="number" value={form.wage || ""} onChange={(e) => set("wage", Number(e.target.value))} required />
        </label>
        <label>주 소정근로일 <input type="number" min={1} max={7} value={form.workDays} onChange={(e) => set("workDays", Number(e.target.value))} /></label>
        <label>하루 소정근로시간 <input type="number" min={1} max={12} step={1} value={form.workHours} onChange={(e) => set("workHours", Number(e.target.value))} /></label>
        <label>입사일 <input type="date" value={form.joinedOn} onChange={(e) => set("joinedOn", e.target.value)} required /></label>
        <label className="check"><input type="checkbox" checked={form.insured} onChange={(e) => set("insured", e.target.checked)} /> 4대보험 가입</label>
        <div className="btns end">
          <button type="button" onClick={onClose}>취소</button>
          <button className="primary" type="submit">추가</button>
        </div>
      </form>
    </Dialog>
  );
}
