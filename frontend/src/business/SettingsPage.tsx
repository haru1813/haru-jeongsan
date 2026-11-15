import { useEffect, useState, type FormEvent } from "react";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";
import { useLayout } from "../layout/OwnerLayout";
import { getBusiness, updateBusiness } from "./businessApi";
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
    try {
      await updateBusiness({ name: form.name.trim(), size: form.size, payday: form.payday });
      reloadBusiness();
      toast("설정을 저장했어요.");
    } catch (err) {
      toast((err as Error).message);
    }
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
        {/* 최저시급은 사장님이 바꾸는 값이 아니다 — 운영자가 해마다 고시 금액을 넣는다 */}
        <label>올해 최저시급 <input value={form.minWage ? `${form.minWage.toLocaleString()}원` : "미등록"} readOnly /></label>
        <div className="btns">
          <button className="primary" type="submit">저장</button>
        </div>
      </form>
    </section>
  );
}
