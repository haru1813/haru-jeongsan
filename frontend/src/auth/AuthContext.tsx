// 로그인한 사람(사장님 / 직원)을 앱 어디서나 꺼내 쓰게 한다.
import { createContext, useContext, useState, type ReactNode } from "react";
import * as authApi from "./authApi";
import type { Session } from "./types";

type AuthValue = {
  session: Session | null;
  ownerLogin: (loginId: string, password: string) => Promise<void>;
  ownerSignup: (input: authApi.SignupInput) => Promise<void>;
  verifyStaffCode: (phone: string, code: string) => Promise<void>;
  demoStaffLogin: () => Promise<void>;
  logout: () => Promise<void>;
};

const AuthContext = createContext<AuthValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(authApi.loadSession);

  const value: AuthValue = {
    session,
    ownerLogin: async (loginId, password) => setSession(await authApi.ownerLogin(loginId, password)),
    ownerSignup: async (input) => setSession(await authApi.ownerSignup(input)),
    verifyStaffCode: async (phone, code) => setSession(await authApi.verifyStaffCode(phone, code)),
    demoStaffLogin: async () => setSession(await authApi.demoStaffLogin()),
    logout: async () => {
      await authApi.logout().catch(() => {});
      setSession(null);
    },
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthValue {
  const value = useContext(AuthContext);
  if (!value) throw new Error("AuthProvider 안에서만 쓸 수 있습니다");
  return value;
}
