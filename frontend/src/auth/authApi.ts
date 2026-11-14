// 로그인 · 가입. 지금은 화면 흐름만 흉내 낸다.
//   실제 서비스: 사장님 = 카카오 OAuth, 직원 = 알림톡 링크 + 휴대폰 인증 (가입 없음)
import { db, delay } from "../mock/mockDb";
import type { Session } from "./types";

const SESSION_KEY = "harujeongsan-session";

export function loadSession(): Session | null {
  try {
    const raw = localStorage.getItem(SESSION_KEY);
    return raw ? (JSON.parse(raw) as Session) : null;
  } catch {
    return null;
  }
}

function saveSession(session: Session | null) {
  try {
    if (session) localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    else localStorage.removeItem(SESSION_KEY);
  } catch {
    // 저장이 막혀도 이번 화면에서는 동작
  }
}

/** 카카오 로그인 — 사업장이 아직 없으면 등록 화면으로 보내야 한다 */
export async function kakaoLogin(): Promise<{ session: Session; needsOnboarding: boolean }> {
  await delay();
  const session: Session = { role: "OWNER" };
  saveSession(session);
  return { session, needsOnboarding: db.business === null };
}

const digits = (s: string) => s.replace(/\D/g, "");
let pendingEmployeeId: string | null = null;

/** 인증번호 발송 — 사장님이 등록한 번호만 받는다 */
export async function sendStaffCode(phone: string): Promise<void> {
  await delay();
  const employee = db.employees.find((e) => digits(e.phone) === digits(phone));
  if (!employee) throw new Error("등록된 번호가 아니에요. 사장님께 확인해 주세요.");
  pendingEmployeeId = employee.id;
  // 데모라서 인증번호는 123456 으로 고정
}

export async function verifyStaffCode(code: string): Promise<Session> {
  await delay();
  if (!pendingEmployeeId) throw new Error("인증번호를 먼저 받아 주세요.");
  if (code !== "123456") throw new Error("인증번호가 맞지 않아요.");
  const session: Session = { role: "STAFF", employeeId: pendingEmployeeId };
  pendingEmployeeId = null;
  saveSession(session);
  return session;
}

export function logout() {
  saveSession(null);
}
