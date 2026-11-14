// 로그인 · 가입. 지금은 화면 흐름만 흉내 낸다.
//   실제 서비스(스프링): 사장님 = 아이디·비밀번호, 직원 = 휴대폰 인증번호 (가입 없음)
//   SNS(카카오) 로그인은 다루지 않는다 — 기업 대상 서비스라 필수가 아니라고 판단
import { commit, db, delay } from "../mock/mockDb";
import type { Session } from "./types";

const SESSION_KEY = "harujeongsan-session";

const digits = (s: string) => s.replace(/\D/g, "");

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

// 형식 규칙은 스프링 OwnerSignupRequest 와 같다
const LOGIN_ID = /^[A-Za-z0-9_]{4,20}$/;
const PASSWORD = /^(?=.*[A-Za-z])(?=.*\d).{8,64}$/;

export type SignupInput = { loginId: string; password: string; name: string; phone: string };

/** 사장님 회원가입 — 가입하면 바로 로그인 상태, 다음은 사업장 등록 */
export async function ownerSignup(input: SignupInput): Promise<Session> {
  await delay();
  const loginId = input.loginId.trim().toLowerCase();
  if (!LOGIN_ID.test(loginId)) throw new Error("아이디는 영문·숫자·밑줄 4~20자");
  if (!PASSWORD.test(input.password)) throw new Error("비밀번호는 영문과 숫자를 섞어 8자 이상");
  if (!input.name.trim()) throw new Error("이름을 입력하세요");
  if (!/^01\d{8,9}$/.test(digits(input.phone))) throw new Error("휴대폰 번호를 확인하세요");
  if (db.owners.some((o) => o.loginId === loginId)) throw new Error("이미 쓰고 있는 아이디예요");

  db.owners = [...db.owners, { loginId, password: input.password, name: input.name.trim(), phone: digits(input.phone) }];
  commit();
  const session: Session = { role: "OWNER" };
  saveSession(session);
  return session;
}

/** 사장님 로그인 — 아이디가 없든 비밀번호가 틀리든 같은 문구 (있는 아이디를 알아내지 못하게) */
export async function ownerLogin(loginId: string, password: string): Promise<Session> {
  await delay();
  const owner = db.owners.find((o) => o.loginId === loginId.trim().toLowerCase());
  if (!owner || owner.password !== password) throw new Error("아이디 또는 비밀번호가 맞지 않습니다");
  const session: Session = { role: "OWNER" };
  saveSession(session);
  return session;
}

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
