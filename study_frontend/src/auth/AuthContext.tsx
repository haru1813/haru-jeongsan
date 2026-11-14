// 로그인한 사람(사장님 / 직원)을 앱 어디서나 꺼내 쓰게 한다.
import { createContext, useContext, useState, type ReactNode } from "react";
import type { Session } from "./types";

type AuthValue = {
  session: Session | null;
  kakaoLogin: () => Promise<{ needsOnboarding: boolean }>;
  verifyStaffCode: (code: string) => Promise<void>;
  logout: () => void;
};

export function AuthProvider({ children }: { children: ReactNode }){}