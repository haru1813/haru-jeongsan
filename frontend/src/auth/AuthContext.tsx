// 로그인한 사람(사장님 / 직원)을 앱 어디서나 꺼내 쓰게 한다.
import { createContext, useContext, useState, type ReactNode } from "react";
import * as authApi from "./authApi";
import type { Session } from "./types";

type AuthValue = {
  session: Session | null;
  kakaoLogin: () => Promise<{ needsOnboarding: boolean }>;
  verifyStaffCode: (code: string) => Promise<void>;
  logout: () => void;
};

const AuthContext = createContext<AuthValue | null>(null);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(authApi.loadSession);

  const value: AuthValue = {
    session,
    kakaoLogin: async () => {
      const result = await authApi.kakaoLogin();
      setSession(result.session);
      return { needsOnboarding: result.needsOnboarding };
    },
    verifyStaffCode: async (code) => setSession(await authApi.verifyStaffCode(code)),
    logout: () => {
      authApi.logout();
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
