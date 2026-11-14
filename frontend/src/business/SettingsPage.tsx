import { useEffect, useState, type FormEvent } from "react";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";
import { useLayout } from "../layout/OwnerLayout";
import { getBusiness, resetDemo, updateBusiness } from "./businessApi";
import type { Business, BusinessSize } from "./types";

export function SettingsPage() {
  const toast = useToast();
  const { reloadBusiness } = useLayout();
  const { data } = useLoad(getBusiness);
  const [form, setForm] = useState<Business | null>(null);

  // 불러온 값을 입력칸 초기값으로 한 번 채운다
  useEffect(() => setForm(data), [data]);
  if (!form) return <p className="muted">불러오는 중…</p>;

  const save = async (e: FormEvent) => {
    e.preventDefault();
    await updateBusiness({ ...form, name: form.name.trim() || "내 사업장" });
    reloadBusiness();
    toast("설정을 저장했어요.");
  };

  const reset = async () => {
    if (!confirm("직원 · 출퇴근 · 발송 기록을 데모 데이터로 되돌릴까요?")) return;
    await resetDemo();
    toast("데모 데이터로 초기화했어요.");
  };

  return (
    <section>
      <h2>사업장 설정</h2>
      <form className="panel narrow" onSubmit={save}>
        <label>사업장 이름 <input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} /></label>
        <label>상시 근로자 수
          <select value={form.size} onChange={(e) => setForm({ ...form, size: e.target.value as BusinessSize })}>
            <option value="UNDER_5">5인 미만 (연장 · 야간 가산 미적용)</option>
            <option value="OVER_5">5인 이상 (연장 · 야간 50% 가산)</option>
          </select>
        </label>
        <label>임금 지급일 (매월) <input type="number" min={1} max={31} value={form.payday} onChange={(e) => setForm({ ...form, payday: Number(e.target.value) })} /></label>
        <label>최저시급 (2026) <input type="number" value={form.minWage} onChange={(e) => setForm({ ...form, minWage: Number(e.target.value) })} /></label>
        <div className="btns">
          <button className="primary" type="submit">저장</button>
          <button className="danger" type="button" onClick={reset}>데모 데이터 초기화</button>
        </div>
      </form>
    </section>
  );
}
