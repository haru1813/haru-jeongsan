export type PayType = "HOURLY" | "MONTHLY";

/** 근로계약서 상태: 작성 전 → 서명 요청 → 서명 완료 */
export type ContractStatus = "NONE" | "SENT" | "SIGNED";

export type Employee = {
  id: number;
  name: string;
  phone: string;
  payType: PayType;
  wage: number;        // 시급제면 시급, 월급제면 월급
  workDays: number;    // 주 소정근로일
  workHours: number;   // 하루 소정근로시간
  joinedOn: string;
  insured: boolean;    // 4대보험 가입
  contractStatus: ContractStatus;
};

export type NewEmployee = Omit<Employee, "id" | "contractStatus">;
