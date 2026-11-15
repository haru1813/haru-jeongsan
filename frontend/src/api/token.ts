// 로그인 정보 보관함 — http.ts 와 authApi.ts 가 같이 쓴다 (서로를 import 하면 순환이 생겨서 따로 뺐다)
//   access token(15분)은 sessionStorage 에. refresh token(14일)은 서버가 httpOnly 쿠키로 주니 여기 없다.
//   ★직원 ID 는 저장하지 않는다★ — 누구인지는 서버가 토큰을 보고 판단한다.
import type { Session } from "../auth/types";

const TOKEN_KEY = "harujeongsan-token";
const SESSION_KEY = "harujeongsan-session";

export const tokenStore = {
  token(): string | null {
    try {
      return sessionStorage.getItem(TOKEN_KEY);
    } catch {
      return null;
    }
  },

  session(): Session | null {
    try {
      const raw = sessionStorage.getItem(SESSION_KEY);
      return raw ? (JSON.parse(raw) as Session) : null;
    } catch {
      return null;
    }
  },

  save(token: string, session: Session) {
    sessionStorage.setItem(TOKEN_KEY, token);
    sessionStorage.setItem(SESSION_KEY, JSON.stringify(session));
  },

  /** refresh 로 access token 만 새로 받았을 때 */
  updateToken(token: string) {
    sessionStorage.setItem(TOKEN_KEY, token);
  },

  clear() {
    sessionStorage.removeItem(TOKEN_KEY);
    sessionStorage.removeItem(SESSION_KEY);
  },
};
