import { tokenStore } from './token'

/**
 * 스프링 API 호출 공통 함수.
 * - 로그인돼 있으면 모든 요청에 "Authorization: Bearer access token" 을 붙인다
 * - 401 이면 refresh 를 한 번 시도하고, 성공하면 원래 요청을 다시 보낸다 (사용자는 모른다)
 * - 실패하면 서버가 보낸 { message } 를 Error 로 던진다 → 화면은 mock 때와 똑같이 catch 하면 된다
 */
export async function http<T>(url: string, init?: RequestInit): Promise<T> {
  let res = await send(url, init)

  if (res.status === 401 && tokenStore.token()) {
    if (await refreshOnce()) {
      res = await send(url, init) // 새 토큰으로 한 번만 다시
    } else {
      tokenStore.clear()
      location.href = `/login?redirect=${encodeURIComponent(location.pathname)}`
    }
  }

  if (!res.ok) {
    const body = await res.json().catch(() => null)
    throw new Error(body?.message ?? `요청 실패 (${res.status})`)
  }
  // 204 No Content — 승인·반려·로그아웃처럼 돌려줄 내용이 없는 응답
  return res.status === 204 ? (undefined as T) : ((await res.json()) as T)
}

function send(url: string, init?: RequestInit) {
  const token = tokenStore.token()
  return fetch(url, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...init?.headers,
    },
  })
}

/**
 * ★동시에 401 이 여러 개 와도 refresh 는 한 번만★
 * 서버는 refresh 할 때마다 refresh token 을 바꾼다(회전). 화면에서 요청 3개가 동시에 401 을 받고
 * 각자 refresh 를 부르면, 첫 번째가 토큰을 바꾼 뒤라 나머지 둘은 옛 토큰으로 실패해 로그아웃된다.
 * 그래서 진행 중인 refresh 가 있으면 새로 부르지 않고 그 결과를 같이 기다린다.
 */
let refreshing: Promise<boolean> | null = null

function refreshOnce(): Promise<boolean> {
  refreshing ??= (async () => {
    try {
      // refresh token 은 httpOnly 쿠키라 자바스크립트가 못 읽는다 — 브라우저가 알아서 붙인다
      const res = await fetch('/api/auth/refresh', { method: 'POST' })
      if (!res.ok) return false
      const { accessToken } = (await res.json()) as { accessToken: string }
      tokenStore.updateToken(accessToken)
      return true
    } catch {
      return false
    } finally {
      refreshing = null
    }
  })()
  return refreshing
}
