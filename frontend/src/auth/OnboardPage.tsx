// 사장님 첫 가입 — 사업장 정보 세 가지만 받는다. 반려됐으면 사유를 보여주고 다시 신청받는다.
import { useEffect, useState, type FormEvent } from "react";
import { Navigate, useNavigate } from "react-router-dom";
import { getBusiness, registerBusiness } from "../business/businessApi";
import type { BusinessSize } from "../business/types";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";

export function OnboardPage() {
  const navigate = useNavigate();
  const toast = useToast();
  const { data: business, loaded } = useLoad(getBusiness);
  const [name, setName] = useState("");
  const [size, setSize] = useState<BusinessSize>("UNDER_5");
  const [payday, setPayday] = useState(10);

  // 반려된 신청이면 전에 쓴 값을 채워 둔다
  useEffect(() => {
    if (!business) return;
    setName(business.name);
    setSize(business.size);
    setPayday(business.payday);
  }, [business]);

  if (!loaded) return <p className="screen muted">불러오는 중…</p>;
  // 승인 대기 · 승인됨이면 등록할 게 없다
  if (business && business.status !== "REJECTED") return <Navigate to="/app" replace />;

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      await registerBusiness({ name: name.trim(), size, payday });
      toast("등록했어요. 운영자가 확인 전화를 드린 뒤 승인해요.");
      navigate("/app");
    } catch (err) {
      toast((err as Error).message);
    }
  };

  return (
    <section className="screen">
      <form className="auth-card" onSubmit={submit}>
        <h2>{business ? "사업장 다시 신청" : "사업장 등록"}</h2>
        {business?.rejectReason && <p className="hint">반려 사유: {business.rejectReason}</p>}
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
        <button className="primary big" type="submit">{business ? "다시 신청하기" : "등록 신청"}</button>
      </form>
    </section>
  );
}
