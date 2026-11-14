import type { ApprovalStatus, BusinessSize } from './api/types'

export const won = (n: number) => `${n.toLocaleString('ko-KR')}원`

export const sizeLabel: Record<BusinessSize, string> = {
  UNDER_5: '5인 미만',
  OVER_5: '5인 이상',
}

export const statusLabel: Record<ApprovalStatus, string> = {
  PENDING: '승인 대기',
  APPROVED: '승인',
  REJECTED: '반려',
}
