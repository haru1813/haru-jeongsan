import { delay } from './mockDb'
import type { AdminSession } from './types'

// ★데모 전용 계정★ — 진짜 서버에서는 스프링이 admin_user 테이블의 BCrypt 해시와 비교한다.
//   화면 코드에 비밀번호가 있으면 누구나 볼 수 있으니, 백엔드가 생기면 이 목록은 통째로 지운다.
const DEMO_ADMINS = [{ loginId: 'admin', password: 'admin1234', name: '운영자' }]

// 브라우저 창을 닫으면 로그아웃되도록 sessionStorage 에 둔다 (관리자 화면은 오래 열어두지 않는다)
const SESSION_KEY = 'harujeongsan-admin-session'

export const authApi = {
  async login(loginId: string, password: string): Promise<AdminSession> {
    await delay()
    const admin = DEMO_ADMINS.find((a) => a.loginId === loginId && a.password === password)
    // 아이디가 틀렸는지 비밀번호가 틀렸는지 알려주지 않는다 — 있는 아이디를 알아내는 데 쓰일 수 있다
    if (!admin) throw new Error('아이디 또는 비밀번호가 맞지 않습니다')

    const session: AdminSession = { loginId: admin.loginId, name: admin.name }
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(session))
    return session
  },

  /** 새로고침해도 로그인이 유지되게, 저장된 세션을 꺼낸다 */
  current(): AdminSession | null {
    try {
      const raw = sessionStorage.getItem(SESSION_KEY)
      return raw ? (JSON.parse(raw) as AdminSession) : null
    } catch {
      return null
    }
  },

  logout() {
    sessionStorage.removeItem(SESSION_KEY)
  },
}
