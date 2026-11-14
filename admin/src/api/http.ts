import { tokenStore } from './token'

/**
 * 스프링 API 호출 공통 함수.
 * - 로그인돼 있으면 모든 요청에 "Authorization: Bearer 토큰" 을 붙인다
 * - 실패하면 서버가 보낸 { message } 를 Error 로 던진다 → 화면은 mock 때와 똑같이 catch 하면 된다
 */
export async function http<T>(url: string, init?: RequestInit): Promise<T> {
  const token = tokenStore.token()
  const res = await fetch(url, {
    ...init,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...init?.headers,
    },
  })

  // 토큰이 만료됐거나 틀림 → 보관함을 비우고 로그인 화면으로 (로그인 요청 자체의 401 은 제외)
  if (res.status === 401 && token) {
    tokenStore.clear()
    location.href = `/login?redirect=${encodeURIComponent(location.pathname)}`
  }

  if (!res.ok) {
    const body = await res.json().catch(() => null)
    throw new Error(body?.message ?? `요청 실패 (${res.status})`)
  }
  return (await res.json()) as T
}
