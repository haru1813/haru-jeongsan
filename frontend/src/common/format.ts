export const won = (n: number) => `${Math.round(n).toLocaleString("ko-KR")}원`;

/** 원 단위 절사 — 4대보험료 · 세금은 10원 미만을 버린다 */
export const floor10 = (n: number) => Math.floor(n / 10) * 10;

export const hours = (minutes: number) => (minutes / 60).toFixed(1);
