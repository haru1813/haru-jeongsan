// 사장님 로그인 — 사업장 등록 전이면 /app 이 알아서 /onboard 로 보낸다 (OwnerLayout)
import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useToast } from "../common/Toast";
import { useAuth } from "./AuthContext";

export function OwnerLoginPage() {
  const { ownerLogin } = useAuth();
  const navigate = useNavigate();
  const toast = useToast();
  const [loginId, setLoginId] = useState("");
  const [password, setPassword] = useState("");

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      await ownerLogin(loginId, password);
      navigate("/app");
    } catch (err) {
      toast((err as Error).message);
      setPassword("");
    }
  };

  return (
    <section className="screen">
      <form className="auth-card" onSubmit={submit}>
        <h2>사장님 로그인</h2>
        <label>아이디
          <input value={loginId} onChange={(e) => setLoginId(e.target.value)} autoComplete="username" required />
        </label>
        <label>비밀번호
          <input type="password" value={password} onChange={(e) => setPassword(e.target.value)} autoComplete="current-password" required />
        </label>
        <button className="primary big" type="submit">로그인</button>
        <Link to="/signup" className="link">처음이에요 → 회원가입</Link>
        <Link to="/" className="link">← 처음으로</Link>
      </form>
    </section>
  );
}
