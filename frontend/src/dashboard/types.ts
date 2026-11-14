/** 할 일 위험도: 법 위반 > 법적 의무 > 진행 중 > 일반 업무 */
export type TodoLevel = "VIOLATION" | "DUTY" | "PENDING" | "TASK";

export type Todo = {
  level: TodoLevel;
  text: string;
  law?: string;   // 근거 조문
  link: string;   // 바로가기 주소
};

export type TodayAttendance = {
  name: string;
  clockIn: string | null;
  clockOut: string | null;
};

export type ScheduleItem = {
  name: string;
  date: string;      // "11/10"
  daysLeft: number;
};

export type Dashboard = {
  month: string;
  employeeCount: number;
  laborCost: number;
  unsignedContracts: number;
  payslipsSent: number;
  todos: Todo[];
  todayAttendance: TodayAttendance[];
  schedule: ScheduleItem[];
};
