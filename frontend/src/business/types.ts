/** 상시 근로자 수 — 5인 이상부터 연장 · 야간 가산수당(50%)이 붙는다 */
export type BusinessSize = "UNDER_5" | "OVER_5";

/** 운영자 승인 상태 — 승인(APPROVED) 전에는 직원 · 급여 기능을 못 쓴다 */
export type ApprovalStatus = "PENDING" | "APPROVED" | "REJECTED";

export type Business = {
  name: string;
  size: BusinessSize;
  payday: number;          // 매월 임금 지급일
  minWage: number | null;  // 그해 최저시급 — 서버가 min_wage 테이블에서 찾아 붙인다
  status: ApprovalStatus;
  rejectReason: string | null;
};

export type BusinessInput = Pick<Business, "name" | "size" | "payday">;
