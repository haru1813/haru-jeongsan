// 사장님 화면의 뼈대 — 위 머리말 + 왼쪽 메뉴 + 오른쪽 본문(Outlet).
import { Navigate, NavLink, Outlet, useNavigate, useOutletContext } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";
import { getBusiness } from "../business/businessApi";
import { useLoad } from "../common/useLoad";

/** 설정에서 사업장 이름을 바꾸면 머리말도 다시 불러오게 한다 */
type LayoutContext = { reloadBusiness: () => void };
export const useLayout = () => useOutletContext<LayoutContext>();

const MENU = [
  { to: "/app", label: "대시보드", end: true },
  { to: "/app/employees", label: "직원" },
  { to: "/app/contracts", label: "근로계약서" },
  { to: "/app/attendance", label: "출퇴근" },
  { to: "/app/payroll", label: "급여·명세서" },
  { to: "/app/settings", label: "설정" },
];

export function OwnerLayout() {
  const { logout } = useAuth();
  const navigate = useNavigate();
  const { data: business, loaded, reload: reloadBusiness } = useLoad(getBusiness);

  // 사업장 등록 전 · 반려됐으면 어느 주소로 들어와도 등록 화면으로
  if (loaded && (!business || business.status === "REJECTED")) return <Navigate to="/onboard" replace />;
  // ★승인 전에는 서버가 사장님 API 를 전부 403 으로 막는다★ — 메뉴 대신 대기 안내만
  const pending = business?.status === "PENDING";

  return (
    <>
      <header className="topbar">
        <div className="brand">
          <span className="logo">하</span>
          <div>
            <strong>하루정산</strong>
            <small>사장님 혼자 5분이면 끝나는 급여·근태·근로계약</small>
          </div>
        </div>
        <div className="biz">
          <span className="biz-name">{business?.name}</span>
          {business && <span className="biz-badge">{business.size === "OVER_5" ? "5인 이상" : "5인 미만"}</span>}
          <button className="link" onClick={async () => { await logout(); navigate("/"); }}>로그아웃</button>
        </div>
      </header>
      {pending ? (
        <section className="screen">
          <div className="auth-card">
            <h2>승인 대기 중이에요</h2>
            <p className="muted">운영자가 확인 전화를 드린 뒤 승인해요. 승인되면 직원 · 급여 기능을 쓸 수 있어요.</p>
            <button onClick={reloadBusiness}>승인됐는지 다시 확인</button>
          </div>
        </section>
      ) : (
      <div className="layout">
        <nav className="sidebar">
          {MENU.map((m) => (
            <NavLink key={m.to} to={m.to} end={m.end}>{m.label}</NavLink>
          ))}
        </nav>
        <main>
          <Outlet context={{ reloadBusiness } satisfies LayoutContext} />
        </main>
      </div>
      )}
    </>
  );
}
