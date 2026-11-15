// 직원 화면 API.
//   ★어떤 함수도 직원 ID 를 매개변수로 받지 않는다★ — 스프링이 토큰(@AuthenticationPrincipal)에서 꺼낸다.
//   화면이 ID 를 넘기는 구조면, 요청의 ID 만 바꿔서 동료 급여를 볼 수 있다 (IDOR).
import { http, post } from "../api/http";
import type { BusinessSize } from "../business/types";
import type { ContractStatus } from "../employee/types";
import type { PayrollRow } from "../payroll/types";

export type StaffHome = {
  businessName: string;
  size: BusinessSize;   // 명세서 표시용 — 직원은 사장님 API 를 못 부르니 여기 같이 온다
  payday: number;
  name: string;
  contractStatus: ContractStatus;
  today: { clockIn: string; clockOut: string | null } | null;
  week: { date: string; dow: string; minutes: number; working: boolean }[];
  weekMinutes: number;
  payslip: { month: string; sent: boolean };
};

export function getMyHome(): Promise<StaffHome> {
  return http<StaffHome>("/api/staff/home");
}

export async function clockMine(): Promise<"IN" | "OUT"> {
  return (await post<{ result: "IN" | "OUT" }>("/api/staff/clock")).result;
}

export async function signMyContract(): Promise<void> {
  await post("/api/staff/contract/sign");
}

/** 발송된 명세서만 볼 수 있다 (아니면 서버가 404) */
export function getMyPayslip(month: string): Promise<PayrollRow> {
  return http<PayrollRow>(`/api/staff/payslips/${month}`);
}
