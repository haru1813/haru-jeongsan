export type AttendanceRecord = {
  id: string;
  employeeId: string;
  date: string;
  clockIn: string;          // "09:00"
  clockOut: string | null;  // null = 아직 근무 중
  breakMinutes: number;
};

export type NewAttendance = Omit<AttendanceRecord, "id">;
