import type { BusinessSize } from "../business/types";
import type { ContractStatus, PayType } from "../employee/types";

/** 근로계약서 내용 — 스프링 ContractTerms 와 같은 모양. 보낸 순간의 값이 얼려져 있다 */
export type ContractTerms = {
  businessName: string;
  businessSize: BusinessSize;
  employeeName: string;
  startDate: string;
  workplace: string;
  duty: string;
  workDays: number;
  workHours: number;
  startTime: string;   // "09:00"
  endTime: string;
  breakMinutes: number;
  weeklyHoliday: string; // "일"
  payType: PayType;
  wage: number;
  payday: number;
  insured: boolean;
};

/** 계약서 한 장 (사장님 · 직원 · 문자 링크 공통). terms 가 null = 내용 없는 예전 계약서 */
export type Contract = {
  status: Exclude<ContractStatus, "NONE">;
  terms: ContractTerms | null;
  termsHash: string | null;
  sentAt: string;
  viewedAt: string | null;
  signedAt: string | null;
  signedName: string | null;
};

/** 사장님이 계약서마다 입력하는 칸 — 나머지는 직원 정보에서 */
export type ContractForm = {
  workplace: string;
  duty: string;
  startTime: string;
  breakMinutes: number;
  weeklyHoliday: string;
};
