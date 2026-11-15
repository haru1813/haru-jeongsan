import { http, post } from "../api/http";
import type { Employee, NewEmployee } from "./types";

export function findEmployees(): Promise<Employee[]> {
  return http<Employee[]>("/api/owner/employees");
}

export function addEmployee(input: NewEmployee): Promise<Employee> {
  return post<Employee>("/api/owner/employees", input);
}

/** 출퇴근 기록도 같이 지운다. 명세서 · 계약서가 있으면 3년 보존 의무라 서버가 거절(409)한다 */
export function removeEmployee(id: number): Promise<void> {
  return http<void>(`/api/owner/employees/${id}`, { method: "DELETE" });
}
