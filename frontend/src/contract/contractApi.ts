import { post } from "../api/http";

/** 서명 요청 (알림톡 발송은 아직 — 상태만 SENT 로). 서명은 직원이 직원 화면에서 한다 */
export async function requestSignature(employeeId: number): Promise<void> {
  await post(`/api/owner/employees/${employeeId}/contract`);
}
