/**
 * 스프링 API 호출 공통 함수.
 * 실패하면 서버가 보낸 { message } 를 Error 로 던진다 → 화면은 mock 때와 똑같이 catch 하면 된다.
 */
export async function http<T>(url: string, init?: RequestInit): Promise<T> {
  const res = await fetch(url, {
    ...init,
    headers: { 'Content-Type': 'application/json', ...init?.headers },
  })

  if (!res.ok) {
    const body = await res.json().catch(() => null)
    throw new Error(body?.message ?? `요청 실패 (${res.status})`)
  }
  return (await res.json()) as T
}
