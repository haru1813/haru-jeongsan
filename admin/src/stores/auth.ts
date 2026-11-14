import { ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '@/api/authApi'
import type { AdminSession } from '@/api/types'

/** 로그인한 운영자 — 라우터 가드, 메뉴의 이름 · 로그아웃 버튼이 같이 쓴다 */
export const useAuthStore = defineStore('auth', () => {
  const session = ref<AdminSession | null>(authApi.current())

  async function login(loginId: string, password: string) {
    session.value = await authApi.login(loginId, password)
  }

  async function logout() {
    await authApi.logout()
    session.value = null
  }

  return { session, login, logout }
})
