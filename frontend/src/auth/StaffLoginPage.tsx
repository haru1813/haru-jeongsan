// 직원 본인 확인 — 회원가입 없이 휴대폰 번호 + 인증번호만.
import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useToast } from "../common/Toast";
import { useAuth } from "./AuthContext";
import { sendStaffCode } from "./authApi";

export function StaffLoginPage() {
  const { verifyStaffCode } = useAuth();
  const navigate = useNavigate();
  const toast = useToast();
  const [phone, setPhone] = useState("");
  const [code, setCode] = useState("");
  const [codeSent, setCodeSent] = useState(false);

  const sendCode = async () => {
    try {
      await sendStaffCode(phone);
      setCodeSent(true);
      toast("인증번호를 보냈어요. 3분 안에 입력해 주세요.");
    } catch (e) {
      toast((e as Error).message);
    }
  };

  const verify = async (e: FormEvent) => {
    e.preventDefault();
    try {
      await verifyStaffCode(phone, code);
      toast("본인 확인이 끝났어요.");
      navigate("/me");
    } catch (err) {
      toast((err as Error).message);
    }
  };

  return (
    <section className="screen">
      <form className="auth-card" onSubmit={verify}>
        <h2>직원 본인 확인</h2>
        <p className="muted">사장님이 등록한 휴대폰 번호로 인증해 주세요.</p>
        <label>휴대폰 번호
          <input value={phone} onChange={(e) => setPhone(e.target.value)} placeholder="010-0000-0000" required />
        </label>
        <button type="button" onClick={sendCode}>인증번호 받기</button>
        {codeSent && (
          <>
            <label>인증번호
              <input value={code} onChange={(e) => setCode(e.target.value)} inputMode="numeric" maxLength={6} />
            </label>
            <button className="primary big" type="submit">확인</button>
          </>
        )}
        <Link to="/" className="link">← 처음으로</Link>
      </form>
    </section>
  );
}
