import { commit, db, delay, resetDb, respond } from "../mock/mockDb";
import type { Business, BusinessInput } from "./types";

const MIN_WAGE_2026 = 10_320;

export async function getBusiness(): Promise<Business | null> {
  await delay();
  return respond(db.business);
}

export async function registerBusiness(input: BusinessInput): Promise<Business> {
  await delay();
  db.business = { ...input, minWage: MIN_WAGE_2026 };
  commit();
  return respond(db.business);
}

export async function updateBusiness(input: Business): Promise<Business> {
  await delay();
  db.business = { ...input };
  commit();
  return respond(db.business);
}

/** 데모 데이터 초기화 (사업장 정보는 남긴다) */
export async function resetDemo(): Promise<void> {
  await delay();
  resetDb();
}
