// 주소 → 화면 연결.
//   /            시작 화면
//   /signup      사장님 회원가입
//   /login       사장님 로그인
//   /onboard     사업장 등록 (사장님 첫 가입)
//   /staff-login 직원 본인 확인
//   /app/*       사장님 화면 (사장님만)
//   /me          직원 화면 (직원만)
//   /p/:token    문자 링크로 여는 임금명세서 (로그인 없음 — 토큰이 열쇠)
//   /c/:token    문자 링크로 여는 근로계약서 · 서명 (로그인 없음)
import type { ReactNode } from "react";
import { BrowserRouter, Navigate, Route, Routes } from "react-router-dom";
import { AttendancePage } from "./attendance/AttendancePage";
import { AuthProvider, useAuth } from "./auth/AuthContext";
import { OnboardPage } from "./auth/OnboardPage";
import { OwnerLoginPage } from "./auth/OwnerLoginPage";
import { SignupPage } from "./auth/SignupPage";
import { StaffLoginPage } from "./auth/StaffLoginPage";
import type { Session } from "./auth/types";
import { SettingsPage } from "./business/SettingsPage";
import { ToastProvider } from "./common/Toast";
import { ContractsPage } from "./contract/ContractsPage";
import { PublicContractPage } from "./contract/PublicContractPage";
import { DashboardPage } from "./dashboard/DashboardPage";
import { EmployeesPage } from "./employee/EmployeesPage";
import { LandingPage } from "./landing/LandingPage";
import { OwnerLayout } from "./layout/OwnerLayout";
import { PayrollPage } from "./payroll/PayrollPage";
import { PublicPayslipPage } from "./payroll/PublicPayslipPage";
import { StaffHomePage } from "./staff/StaffHomePage";

/**
 * 역할이 맞을 때만 보여준다.
 *   ★화면을 막는 건 편의일 뿐, 진짜 보안은 서버가 한다★ — 이 검사는 주소창으로 들어와도 엉뚱한 화면이
 *   뜨지 않게 하는 정도다. 데이터 접근 권한은 *Api 쪽(나중엔 스프링)이 세션을 보고 판단한다.
 */
function RequireRole({ role, children }: { role: Session["role"]; children: ReactNode }) {
  const { session } = useAuth();
  if (!session) return <Navigate to="/" replace />;
  if (session.role !== role) return <Navigate to={session.role === "OWNER" ? "/app" : "/me"} replace />;
  return children;
}

/** 이미 로그인했으면 시작 화면 대신 자기 화면으로 */
function Home() {
  const { session } = useAuth();
  if (session?.role === "OWNER") return <Navigate to="/app" replace />;
  if (session?.role === "STAFF") return <Navigate to="/me" replace />;
  return <LandingPage />;
}

export default function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ToastProvider>
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/signup" element={<SignupPage />} />
            <Route path="/login" element={<OwnerLoginPage />} />
            <Route path="/onboard" element={<RequireRole role="OWNER"><OnboardPage /></RequireRole>} />
            <Route path="/staff-login" element={<StaffLoginPage />} />
            <Route path="/app" element={<RequireRole role="OWNER"><OwnerLayout /></RequireRole>}>
              <Route index element={<DashboardPage />} />
              <Route path="employees" element={<EmployeesPage />} />
              <Route path="contracts" element={<ContractsPage />} />
              <Route path="attendance" element={<AttendancePage />} />
              <Route path="payroll" element={<PayrollPage />} />
              <Route path="settings" element={<SettingsPage />} />
            </Route>
            <Route path="/me" element={<RequireRole role="STAFF"><StaffHomePage /></RequireRole>} />
            <Route path="/p/:token" element={<PublicPayslipPage />} />
            <Route path="/c/:token" element={<PublicContractPage />} />
            <Route path="*" element={<Navigate to="/" replace />} />
          </Routes>
        </ToastProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}
