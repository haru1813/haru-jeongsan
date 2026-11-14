// 사장님 첫 가입 — 사업장 정보 세 가지만 받는다.
import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { registerBusiness } from "../business/businessApi";
import type { BusinessSize } from "../business/types";
import { useToast } from "../common/Toast";

export function OnboardPage() {
  const navigate = useNavigate();
  const toast = useToast();
  const [name, setName] = useState("");
  const [size, setSize] = useState<BusinessSize>("UNDER_5");
  const [payday, setPayday] = useState(10);

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    const business = await registerBusiness({ name: name.trim(), size, payday });
    toast(`${business.name} 등록 완료! 데모 직원 3명이 들어 있어요.`);
    navigate("/app");
  };

  return (
    <section className="screen">
      <form className="auth-card" onSubmit={submit}>
        <h2>사업장 등록</h2>
        <p className="muted">처음 한 번만 입력하면 돼요. 상시 근로자 수에 따라 수당 계산이 달라져요.</p>
        <label>사업장 이름
          <input value={name} onChange={(e) => setName(e.target.value)} placeholder="예) 하루카페" required />
        </label>
        <label>상시 근로자 수
          <select value={size} onChange={(e) => setSize(e.target.value as BusinessSize)}>
            <option value="UNDER_5">5인 미만</option>
            <option value="OVER_5">5인 이상</option>
          </select>
        </label>
        <label>임금 지급일 (매월)
          <input type="number" min={1} max={31} value={payday} onChange={(e) => setPayday(Number(e.target.value))} required />
        </label>
        <button className="primary big" type="submit">시작하기</button>
      </form>
    </section>
  );
}
