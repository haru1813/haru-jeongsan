/**
 * 로그인한 사람.
 *   ★직원 세션에는 employeeId 가 들어 있다★ — 직원 화면의 API 는 이 값만 믿고,
 *   화면이 넘겨주는 직원 ID 는 받지 않는다. (주소의 ID 만 바꿔 남의 명세서를 보는 IDOR 를 막는 자리)
 */
export type Session =
  | { role: "OWNER" }
  | { role: "STAFF"; employeeId: string };
