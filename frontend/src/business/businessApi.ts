import { http, post } from "../api/http";
import type { Business, BusinessInput } from "./types";

/** 등록 전이면 서버가 204 를 준다 → null */
export async function getBusiness(): Promise<Business | null> {
  return (await http<Business | undefined>("/api/owner/business")) ?? null;
}

/** 처음 등록, 또는 반려된 뒤 다시 신청 — 등록하면 운영자 승인 대기(PENDING) */
export function registerBusiness(input: BusinessInput): Promise<Business> {
  return post<Business>("/api/owner/business", input);
}

/** 승인된 뒤에만 바꿀 수 있다 */
export function updateBusiness(input: BusinessInput): Promise<Business> {
  return http<Business>("/api/owner/business", { method: "PUT", body: JSON.stringify(input) });
}
