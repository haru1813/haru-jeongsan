import { useState } from "react";
import { getBusiness } from "../business/businessApi";
import { won } from "../common/format";
import { useToast } from "../common/Toast";
import { useLoad } from "../common/useLoad";
import { hourlyRate } from "../payroll/calc";
import { AddEmployeeDialog } from "./AddEmployeeDialog";
import { ContractPill } from "./ContractPill";
import { addEmployee, findEmployees, removeEmployee } from "./employeeApi";
import type { NewEmployee } from "./types";

export function EmployeesPage() {
  const toast = useToast();
  const { data: employees, reload } = useLoad(findEmployees);
  const { data: business } = useLoad(getBusiness);
  const [adding, setAdding] = useState(false);

  const add = async (input: NewEmployee) => {
    try {
      await addEmployee(input);
      setAdding(false);
      reload();
      toast("직원을 추가했어요. 근로계약서를 작성해 주세요.");
    } catch (err) {
      toast((err as Error).message);
      throw err; // 입력창이 입력값을 지우지 않게 알린다
    }
  };

  const remove = async (id: number) => {
    if (!confirm("이 직원을 삭제할까요? 출퇴근 기록도 함께 지워져요.")) return;
    try {
      await removeEmployee(id);
      reload();
    } catch (err) {
      toast((err as Error).message);
    }
  };

  return (
    <section>
      <div className="row-between">
        <h2>직원 관리</h2>
        <button className="primary" onClick={() => setAdding(true)}>+ 직원 추가</button>
      </div>
      <div className="table-wrap">
        <table>
          <thead><tr><th>이름</th><th>형태</th><th>급여</th><th>주 근로</th><th>4대보험</th><th>입사일</th><th></th></tr></thead>
          <tbody>
            {employees?.map((e) => (
              <tr key={e.id}>
                <td><strong>{e.name}</strong><br /><span className="muted">{e.phone}</span></td>
                <td>{e.payType === "HOURLY" ? "시급제" : "월급제"} <ContractPill status={e.contractStatus} /></td>
                <td>
                  {e.payType === "HOURLY" ? `시급 ${won(e.wage)}` : `월 ${won(e.wage)}`}
                  {business?.minWage && hourlyRate(e) < business.minWage && <> <span className="pill warn">최저임금 미달</span></>}
                </td>
                <td>주 {e.workDays}일 · 일 {e.workHours}시간</td>
                <td>{e.insured ? <span className="pill ok">가입</span> : <span className="pill">미가입</span>}</td>
                <td>{e.joinedOn}</td>
                <td><button className="link" onClick={() => remove(e.id)}>삭제</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <AddEmployeeDialog open={adding} onClose={() => setAdding(false)} onSubmit={add} />
    </section>
  );
}
