import { commit, db, delay } from "../mock/mockDb";

function findEmployee(id: string) {
  const employee = db.employees.find((e) => e.id === id);
  if (!employee) throw new Error("직원을 찾을 수 없어요.");
  return employee;
}

/** 알림톡으로 서명 링크 발송 (데모: 상태만 바꾼다) */
export async function requestSignature(employeeId: string): Promise<void> {
  await delay();
  const employee = findEmployee(employeeId);
  if (employee.contractStatus !== "SIGNED") employee.contractStatus = "SENT";
  commit();
}

/** 데모용 — 사장님 화면에서 "직원이 서명함" 을 흉내 낸다 */
export async function simulateSigned(employeeId: string): Promise<void> {
  await delay();
  findEmployee(employeeId).contractStatus = "SIGNED";
  commit();
}
