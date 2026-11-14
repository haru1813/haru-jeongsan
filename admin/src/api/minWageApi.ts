import { http } from './http'
import type { MinWage } from './types'

// ★mock → 스프링으로 바뀐 첫 API★ — 함수 이름·모양이 그대로라 MinWageView.vue 는 한 줄도 안 고쳤다
export const minWageApi = {
  /** 최근 연도가 위로 (정렬은 서버가 한다) */
  list() {
    return http<MinWage[]>('/api/admin/min-wages')
  },

  /** 있는 연도면 고치고, 없는 연도면 추가한다 (검증도 서버가 한다) */
  save(year: number, hourlyWage: number) {
    return http<MinWage>(`/api/admin/min-wages/${year}`, {
      method: 'PUT',
      body: JSON.stringify({ hourlyWage }),
    })
  },
}
