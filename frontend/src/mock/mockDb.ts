// 가짜 서버의 저장소. ★화면은 이 파일을 직접 부르지 않는다★ — 반드시 *Api.ts 를 거친다.
//   스프링 백엔드가 생기면 *Api.ts 안만 fetch 로 바꾸고, 이 파일은 통째로 지운다.
//   (시설 예약 프로젝트에서 같은 방식으로 화면을 한 줄도 안 고치고 백엔드로 옮겼다)
import { addDays, dowOf, parseDate, thisMonth, today } from "../common/date";
import type { AttendanceRecord } from "../attendance/types";
import type { Business } from "../business/types";
import type { Employee } from "../employee/types";

/** 가짜 서버라 비밀번호를 그대로 둔다 — 진짜 서버(스프링)는 BCrypt 해시만 저장한다 */
export type OwnerAccount = { loginId: string; password: string; name: string; phone: string };

type Db = {
  owners: OwnerAccount[];
  business: Business | null;              // null = 아직 사업장 등록 전
  employees: Employee[];
  attendance: AttendanceRecord[];
  payslipsSent: Record<string, string[]>; // "2026-11" → 발송한 직원 ID 목록
};

const STORAGE_KEY = "harujeongsan-db-v2"; // v2: 사장님 계정(owners) 추가

export const uid = () => Math.random().toString(36).slice(2, 9);

/** 데모 직원 3명과 이번 달 1일 ~ 오늘 출퇴근 기록 */
function seed(): Db {
  const employees: Employee[] = [
    { id: "e1", name: "이도윤", phone: "010-1111-2222", payType: "MONTHLY", wage: 2_600_000, workDays: 5, workHours: 8, joinedOn: "2025-03-02", insured: true, contractStatus: "SIGNED" },
    { id: "e2", name: "김민지", phone: "010-3333-4444", payType: "HOURLY", wage: 11_000, workDays: 3, workHours: 6, joinedOn: "2026-01-15", insured: false, contractStatus: "NONE" },
    { id: "e3", name: "박서연", phone: "010-5555-6666", payType: "HOURLY", wage: 10_000, workDays: 5, workHours: 5, joinedOn: "2026-06-01", insured: true, contractStatus: "SENT" },
  ];

  const attendance: AttendanceRecord[] = [];
  const end = today();
  for (let date = `${thisMonth()}-01`; date <= end; date = addDays(date, 1)) {
    const dow = dowOf(date);
    const day = parseDate(date).getDate();
    if (!["토", "일"].includes(dow)) {
      attendance.push({ id: uid(), employeeId: "e1", date, clockIn: "09:00", clockOut: day % 6 === 0 ? "20:00" : "18:00", breakMinutes: 60 });
      attendance.push({ id: uid(), employeeId: "e3", date, clockIn: "13:00", clockOut: "18:00", breakMinutes: 0 });
    }
    if (["금", "토", "일"].includes(dow)) {
      attendance.push({ id: uid(), employeeId: "e2", date, clockIn: "17:00", clockOut: "23:00", breakMinutes: 0 });
    }
  }

  return { owners: [], business: null, employees, attendance, payslipsSent: {} };
}

function load(): Db | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    return raw ? (JSON.parse(raw) as Db) : null;
  } catch {
    return null;
  }
}

export let db: Db = load() ?? seed();

/** 바뀐 내용을 저장한다 — 진짜 서버라면 트랜잭션 커밋 자리 */
export function commit() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(db));
  } catch {
    // 저장이 막힌 브라우저에서도 이번 화면은 동작하게 둔다
  }
}

export function resetDb() {
  const { owners, business } = db;
  db = seed();
  db.owners = owners;     // 계정과
  db.business = business; // 사업장 정보는 남기고 데모 데이터만 되돌린다
  commit();
}

// 서버를 부르는 느낌을 내려고 잠깐 기다린다 (로딩 표시를 확인할 수 있다)
export const delay = (ms = 150) => new Promise((resolve) => setTimeout(resolve, ms));

/**
 * 응답은 복사본으로 준다.
 *   ★진짜 서버는 JSON 으로 보내니 항상 새 객체다★ — 저장소 객체를 그대로 주면
 *   화면이 그걸 고치거나, 같은 참조라서 React 가 다시 그리지 않는 일이 생긴다.
 */
export const respond = <T>(value: T): T => structuredClone(value);
