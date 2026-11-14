import { ref } from 'vue'
import { defineStore } from 'pinia'
import { businessApi } from '@/api/businessApi'

/**
 * 승인 대기 건수 — 왼쪽 메뉴의 숫자 배지와 승인 화면이 같이 쓴다.
 *   두 컴포넌트가 같은 값을 봐야 해서 Pinia(전역 상태)에 둔다.
 *   승인 화면에서 처리하면 refresh() 를 불러 배지도 바로 줄어든다.
 */
export const useApprovalStore = defineStore('approval', () => {
  const pendingCount = ref(0)

  async function refresh() {
    pendingCount.value = (await businessApi.listPending()).length
  }

  return { pendingCount, refresh }
})
