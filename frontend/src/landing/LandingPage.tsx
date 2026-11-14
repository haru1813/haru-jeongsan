import { useNavigate } from "react-router-dom";
import { TodoItem } from "../dashboard/TodoItem";

export function LandingPage() {
  const navigate = useNavigate();

  return (
    <section className="screen">
      <div className="landing">
        <div>
          <div className="brand"><span className="logo">하</span><strong>하루정산</strong></div>
          <h1>사장님이 법을 어기기 전에,<br />먼저 알려드려요</h1>
          <p>근로계약서 · 출퇴근 · 임금명세서를 5분 만에.<br />최저임금, 4대보험, 서면 교부 의무까지 자동으로 챙겨요.</p>
          <div className="landing-btns">
            <button className="primary big" onClick={() => navigate("/signup")}>무료로 시작하기</button>
            <button onClick={() => navigate("/login")}>사장님 로그인</button>
            <button className="ghost" onClick={() => navigate("/staff-login")}>
              직원이신가요? 카톡으로 받은 링크로 들어가기
            </button>
          </div>
        </div>
        <ul className="todo landing-preview" aria-hidden="true">
          <TodoItem todo={{ level: "VIOLATION", text: "박서연: 시급 10,000원 — 최저임금 미달", law: "최저임금법 제6조", link: "" }} />
          <TodoItem todo={{ level: "DUTY", text: "김민지 근로계약서 미작성", law: "근로기준법 제17조", link: "" }} />
          <TodoItem todo={{ level: "TASK", text: "11월 임금명세서 발송", law: "근로기준법 제48조②", link: "" }} />
        </ul>
      </div>
    </section>
  );
}
