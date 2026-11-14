// 로그인 정보 보관함 — http.ts 와 authApi.ts 가 같이 쓴다 (서로를 import 하면 순환이 생겨서 따로 뺐다)
// 브라우저 창을 닫으면 로그아웃되도록 sessionStorage 에 둔다
import type { AdminSession } from './types'

const TOKEN_KEY = 'harujeongsan-admin-token'
const SESSION_KEY = 'harujeongsan-admin-session'

export const tokenStore = {
  token(): string | null {
    try {
      return sessionStorage.getItem(TOKEN_KEY)
    } catch {
      return null
    }
  },

  session(): AdminSession | null {
    try {
      const raw = sessionStorage.getItem(SESSION_KEY)
      return raw ? (JSON.parse(raw) as AdminSession) : null
    } catch {
      return null
    }
  },

  save(token: string, session: AdminSession) {
    sessionStorage.setItem(TOKEN_KEY, token)
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(session))
  },

  clear() {
    sessionStorage.removeItem(TOKEN_KEY)
    sessionStorage.removeItem(SESSION_KEY)
  },
}
