import { commit, db, delay, nowText, respond } from './mockDb'

function find(id: number) {
  const business = db.businesses.find((b) => b.id === id)
  if (!business) throw new Error('없는 사업장입니다')
  return business
}

/** 승인 · 반려는 대기 중인 신청에만 할 수 있다 (두 번 누르거나, 다른 운영자가 먼저 처리한 경우를 막는다) */
function findPending(id: number) {
  const business = find(id)
  if (business.status !== 'PENDING') throw new Error('이미 처리된 신청입니다')
  return business
}

export const businessApi = {
  /** 승인 대기 — 오래 기다린 순서대로 */
  async listPending() {
    await delay()
    const pending = db.businesses.filter((b) => b.status === 'PENDING')
    pending.sort((a, b) => a.appliedAt.localeCompare(b.appliedAt))
    return respond(pending)
  },

  async listAll() {
    await delay()
    return respond(db.businesses)
  },

  async approve(id: number) {
    await delay()
    const business = findPending(id)
    business.status = 'APPROVED'
    business.approvedAt = nowText()
    commit()
  },

  async reject(id: number, reason: string) {
    await delay()
    if (!reason.trim()) throw new Error('반려 사유를 입력하세요')
    const business = findPending(id)
    business.status = 'REJECTED'
    business.rejectReason = reason.trim()
    commit()
  },
}
