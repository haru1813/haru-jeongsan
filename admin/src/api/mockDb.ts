// 가짜 서버의 저장소. ★화면은 이 파일을 직접 부르지 않는다★ — 반드시 *Api.ts 를 거친다.
//   스프링에 관리자 API 가 생기면 *Api.ts 안만 fetch('/api/admin/...') 로 바꾸고 이 파일은 지운다.
//   (사장님 화면 frontend/src/mock/mockDb.ts 와 같은 방식)
import type { AdminBusiness, MinWage } from './types'

type Db = {
  businesses: AdminBusiness[]
  minWages: MinWage[]
}

const STORAGE_KEY = 'harujeongsan-admin-db-v1'

function seed(): Db {
  return {
    businesses: [
      { id: 1, name: '골목정비', ownerName: '최정우', ownerPhone: '010-1234-0001', size: 'UNDER_5', payday: 10, status: 'APPROVED', appliedAt: '2026-11-03 10:12', approvedAt: '2026-11-03 15:40', rejectReason: null, employeeCount: 3, payslipsSentThisMonth: 3 },
      { id: 2, name: '달빛카페', ownerName: '한소희', ownerPhone: '010-1234-0002', size: 'UNDER_5', payday: 25, status: 'APPROVED', appliedAt: '2026-11-05 09:30', approvedAt: '2026-11-05 11:02', rejectReason: null, employeeCount: 4, payslipsSentThisMonth: 1 },
      { id: 3, name: '새봄분식', ownerName: '오민석', ownerPhone: '010-1234-0003', size: 'OVER_5', payday: 5, status: 'PENDING', appliedAt: '2026-11-12 14:30', approvedAt: null, rejectReason: null, employeeCount: 0, payslipsSentThisMonth: 0 },
      { id: 4, name: '한빛세탁', ownerName: '윤지아', ownerPhone: '010-1234-0004', size: 'UNDER_5', payday: 15, status: 'PENDING', appliedAt: '2026-11-13 20:05', approvedAt: null, rejectReason: null, employeeCount: 0, payslipsSentThisMonth: 0 },
      { id: 5, name: '테스트상회', ownerName: '김테스트', ownerPhone: '010-0000-0000', size: 'UNDER_5', payday: 1, status: 'REJECTED', appliedAt: '2026-11-08 02:11', approvedAt: null, rejectReason: '통화 불가, 사업자 확인 안 됨', employeeCount: 0, payslipsSentThisMonth: 0 },
    ],
    minWages: [
      { year: 2025, hourlyWage: 10030 },
      { year: 2026, hourlyWage: 10320 },
    ],
  }
}

function load(): Db | null {
  try {
    const raw = localStorage.getItem(STORAGE_KEY)
    return raw ? (JSON.parse(raw) as Db) : null
  } catch {
    return null
  }
}

export const db: Db = load() ?? seed()

/** 바뀐 내용을 저장한다 — 진짜 서버라면 트랜잭션 커밋 자리 */
export function commit() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(db))
  } catch {
    // 저장이 막힌 브라우저에서도 이번 화면은 동작하게 둔다
  }
}

/** 서버를 부르는 느낌을 내려고 잠깐 기다린다 (로딩 표시를 확인할 수 있다) */
export const delay = (ms = 150) => new Promise((resolve) => setTimeout(resolve, ms))

/** 응답은 복사본으로 준다 — 진짜 서버는 JSON 으로 보내니 항상 새 객체다 */
export const respond = <T>(value: T): T => structuredClone(value)

/** "2026-11-14 15:02" — toISOString() 은 UTC 라 한국 시간과 9시간 어긋난다 */
export function nowText() {
  const d = new Date()
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
}
