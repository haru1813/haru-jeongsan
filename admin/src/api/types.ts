/** 상시 근로자 수 — 5인 이상부터 연장 · 야간 가산수당(50%)이 붙는다 */
export type BusinessSize = 'UNDER_5' | 'OVER_5'

/** 가입 승인 상태 — 초기에는 운영자가 사장님과 통화해 보고 직접 승인한다 */
export type ApprovalStatus = 'PENDING' | 'APPROVED' | 'REJECTED'

/** 관리자 화면에서 보는 사업장 (business + owner 를 합친 모양) */
export type AdminBusiness = {
  id: number
  name: string
  ownerName: string
  ownerPhone: string
  size: BusinessSize
  payday: number
  status: ApprovalStatus
  appliedAt: string // "2026-11-12 14:30"
  approvedAt: string | null
  rejectReason: string | null
  employeeCount: number
  payslipsSentThisMonth: number
}

export type MinWage = {
  year: number
  hourlyWage: number
}

/** 로그인한 운영자 — 비밀번호는 담지 않는다 */
export type AdminSession = {
  loginId: string
  name: string
}
