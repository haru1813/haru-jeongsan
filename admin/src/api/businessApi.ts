import { http } from './http'
import type { AdminBusiness } from './types'

// 승인 · 반려 규칙(대기 중일 때만, 반려 사유 필수)은 이제 스프링이 판단한다
export const businessApi = {
  /** 승인 대기 — 오래 기다린 순서대로 (정렬은 서버가) */
  listPending() {
    return http<AdminBusiness[]>('/api/admin/businesses?status=PENDING')
  },

  listAll() {
    return http<AdminBusiness[]>('/api/admin/businesses')
  },

  approve(id: number) {
    return http<void>(`/api/admin/businesses/${id}/approve`, { method: 'POST' })
  },

  reject(id: number, reason: string) {
    return http<void>(`/api/admin/businesses/${id}/reject`, {
      method: 'POST',
      body: JSON.stringify({ reason }),
    })
  },
}
