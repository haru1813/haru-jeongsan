import { http } from './http'
import { tokenStore } from './token'
import type { AdminSession } from './types'

type LoginResponse = AdminSession & { accessToken: string }

// 비밀번호 검사는 전부 스프링이 한다 (admin_user 의 BCrypt 해시 + 5회 잠금). 화면 코드엔 계정 정보가 없다.
export const authApi = {
  async login(loginId: string, password: string): Promise<AdminSession> {
    const { accessToken, ...session } = await http<LoginResponse>('/api/admin/auth/login', {
      method: 'POST',
      body: JSON.stringify({ loginId, password }),
    })
    tokenStore.save(accessToken, session)
    return session
  },

  /** 새로고침해도 로그인이 유지되게, 저장된 세션을 꺼낸다 */
  current(): AdminSession | null {
    return tokenStore.token() ? tokenStore.session() : null
  },

  /** 서버의 refresh token 을 지우고(쿠키도 삭제) 브라우저의 access token 도 버린다 */
  async logout() {
    try {
      await fetch('/api/auth/logout', { method: 'POST' })
    } finally {
      tokenStore.clear()
    }
  },
}
