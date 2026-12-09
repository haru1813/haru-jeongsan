import { http, post } from "../api/http";
import type { Contract, ContractForm } from "./types";

/** 최근 계약서 — 없으면 undefined (서버 204) */
export function getContract(employeeId: number): Promise<Contract | undefined> {
  return http<Contract | undefined>(`/api/owner/employees/${employeeId}/contract`);
}

/** 계약서 보내기 — 서버가 내용을 얼리고 직원 휴대폰으로 서명 링크를 보낸다 (지금은 문자 흉내 = 서버 로그) */
export async function sendContract(employeeId: number, form: ContractForm): Promise<void> {
  await post(`/api/owner/employees/${employeeId}/contract`, form);
}

/** 문자 링크로 열기 — 로그인 없음 */
export function openContractLink(token: string): Promise<Contract> {
  return http<Contract>(`/api/public/contracts/${encodeURIComponent(token)}`);
}

/** 서명 = 이름 직접 입력 + 동의. 이름이 계약서의 근로자 이름과 다르면 서버가 거절한다 */
export async function signContractLink(token: string, signedName: string, agreed: boolean): Promise<void> {
  await post(`/api/public/contracts/${encodeURIComponent(token)}/sign`, { signedName, agreed });
}
