/** 상시 근로자 수 — 5인 이상부터 연장 · 야간 가산수당(50%)이 붙는다 */
export type BusinessSize = "UNDER_5" | "OVER_5";

export type Business = {
  name: string;
  size: BusinessSize;
  payday: number;   // 매월 임금 지급일
  minWage: number;  // 그해 최저시급
};

export type BusinessInput = Pick<Business, "name" | "size" | "payday">;
