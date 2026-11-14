import { commit, db, delay, respond, uid } from "../mock/mockDb";
import type { Employee, NewEmployee } from "./types";

export async function findEmployees(): Promise<Employee[]> {
  await delay();
  return respond(db.employees);
}

export async function addEmployee(input: NewEmployee): Promise<Employee> {
  await delay();
  const employee: Employee = { ...input, id: uid(), contractStatus: "NONE" };
  db.employees = [...db.employees, employee];
  commit();
  return respond(employee);
}

/** 직원을 지우면 출퇴근 기록도 같이 지운다 */
export async function removeEmployee(id: string): Promise<void> {
  await delay();
  db.employees = db.employees.filter((e) => e.id !== id);
  db.attendance = db.attendance.filter((r) => r.employeeId !== id);
  commit();
}
