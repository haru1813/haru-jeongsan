// 서명 칸 — 이름 직접 입력 + 동의 체크. 문자 링크 화면과 직원 화면이 같이 쓴다.
import { useState } from "react";

export function ContractSignForm({ onSign }: { onSign: (signedName: string, agreed: boolean) => Promise<void> }) {
  const [name, setName] = useState("");
  const [agreed, setAgreed] = useState(false);
  const [busy, setBusy] = useState(false);

  const submit = async () => {
    setBusy(true);
    try {
      await onSign(name, agreed);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div className="m-card">
      <label>본인 이름 (계약서의 근로자 이름과 똑같이)
        <input value={name} onChange={(e) => setName(e.target.value)} autoComplete="name" />
      </label>
      <label className="check">
        <input type="checkbox" checked={agreed} onChange={(e) => setAgreed(e.target.checked)} />
        위 계약 내용을 확인했고 동의합니다
      </label>
      <button className="primary big" onClick={submit} disabled={busy || !agreed || !name.trim()}>서명하기</button>
    </div>
  );
}
