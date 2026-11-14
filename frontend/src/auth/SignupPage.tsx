// 사장님 회원가입 — 가입하면 바로 로그인되고, /app 이 사업장 등록(/onboard)으로 보낸다
import { useState, type ChangeEvent, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useToast } from "../common/Toast";
import { useAuth } from "./AuthContext";

export function SignupPage() {
  const { ownerSignup } = useAuth();
  const navigate = useNavigate();
  const toast = useToast();
  const [form, setForm] = useState({ loginId: "", password: "", name: "", phone: "" });

  const set = (key: keyof typeof form) => (e: ChangeEvent<HTMLInputElement>) =>
    setForm({ ...form, [key]: e.target.value });

  const submit = async (e: FormEvent) => {
    e.preventDefault();
    try {
      await ownerSignup(form);
      navigate("/app");
    } catch (err) {
      toast((err as Error).message);
    }
  };

  return (
    <section className="screen">
      <form className="auth-card" onSubmit={submit}>
        <h2>사장님 회원가입</h2>
        <label>아이디
          <input value={form.loginId} onChange={set("loginId")} autoComplete="username" placeholder="영문·숫자 4~20자" required />
        </label>
        <label>비밀번호
          <input type="password" value={form.password} onChange={set("password")} autoComplete="new-password" placeholder="영문+숫자 8자 이상" required />
        </label>
        <label>이름
          <input value={form.name} onChange={set("name")} autoComplete="name" required />
        </label>
        <label>휴대폰 번호
          <input value={form.phone} onChange={set("phone")} autoComplete="tel" placeholder="010-0000-0000" required />
        </label>
        <p className="hint">가입 후 사업장을 등록하면, 운영자가 확인 전화를 드린 뒤 승인해요.</p>
        <button className="primary big" type="submit">가입하기</button>
        <Link to="/login" className="link">이미 가입했어요 → 로그인</Link>
      </form>
    </section>
  );
}
