// 로그인 · 가입 — 스프링 /api/auth/**
//   사장님 = 아이디·비밀번호, 직원 = 휴대폰 인증번호 (가입 없음)
//   SNS(카카오) 로그인은 다루지 않는다 — 기업 대상 서비스라 필수가 아니라고 판단
//   입력 형식 검사는 스프링(OwnerSignupRequest)이 한다. 틀리면 서버 문구가 그대로 토스트로 뜬다.
import { post } from "../api/http";
import { tokenStore } from "../api/token";
import type { Session } from "./types";

export type SignupInput = { loginId: string; password: string; name: string; phone: string };

type OwnerLoginResponse = { accessToken: string; needsOnboarding: boolean };

export function loadSession(): Session | null {
  return tokenStore.session();
}

function start(accessToken: string, session: Session): Session {
  tokenStore.save(accessToken, session);
  return session;
}

/** 사장님 회원가입 — 가입하면 바로 로그인 상태, 다음은 사업장 등록 */
export async function ownerSignup(input: SignupInput): Promise<Session> {
  const res = await post<OwnerLoginResponse>("/api/auth/owner/signup", input);
  return start(res.accessToken, { role: "OWNER" });
}

/** 아이디가 없든 비밀번호가 틀리든 서버는 같은 문구를 준다 (있는 아이디를 알아내지 못하게) */
export async function ownerLogin(loginId: string, password: string): Promise<Session> {
  const res = await post<OwnerLoginResponse>("/api/auth/owner/login", { loginId, password });
  return start(res.accessToken, { role: "OWNER" });
}

/** 인증번호 발송 — 사장님이 등록한 번호만 받는다 (개발 중엔 문자 대신 스프링 로그에 찍힌다) */
export async function sendStaffCode(phone: string): Promise<void> {
  await post<void>("/api/auth/staff/code", { phone });
}

export async function verifyStaffCode(phone: string, code: string): Promise<Session> {
  const res = await post<{ accessToken: string }>("/api/auth/staff/verify", { phone, code });
  return start(res.accessToken, { role: "STAFF" });
}

/** 시연 사이트 전용 — 인증번호 없이 시연 직원으로 들어간다 (demo 프로필이 아니면 서버에 이 주소가 없다) */
export async function demoStaffLogin(): Promise<Session> {
  const res = await post<{ accessToken: string }>("/api/auth/staff/demo");
  return start(res.accessToken, { role: "STAFF" });
}

/** 서버의 refresh token 도 지운다 — 실패해도 화면은 로그아웃 */
export async function logout(): Promise<void> {
  try {
    await post<void>("/api/auth/logout");
  } finally {
    tokenStore.clear();
  }
}
