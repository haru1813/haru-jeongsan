// 급여 계산 — ★화면도 저장소도 모르는 순수 함수만 둔다★
//   같은 입력이면 항상 같은 결과가 나와서 테스트하기 쉽고,
//   나중에 스프링으로 옮길 때도 이 규칙만 그대로 옮기면 된다.
import { floor10 } from "../common/format";
import { mondayOf } from "../common/date";
import type { AttendanceRecord } from "../attendance/types";
import type { BusinessSize } from "../business/types";
import type { Employee } from "../employee/types";
import type { Payroll } from "./types";

/** 2026년 근로자 부담 4대보험 요율 */
export const RATES = {
  pension: 0.0475,
  health: 0.03595,
  longTermCare: 0.1314, // 건강보험료 대비
  employment: 0.009,
};

const toMinutes = (t: string) => {
  const [h, m] = t.split(":").map(Number);
  return h * 60 + m;
};

/** 하루 기록 → 근로 · 연장(8시간 초과) · 야간(22~06시) 분 */
export function dayMinutes(record: AttendanceRecord) {
  if (!record.clockOut) return { worked: 0, overtime: 0, night: 0 };
  const start = toMinutes(record.clockIn);
  let end = toMinutes(record.clockOut);
  if (end < start) end += 24 * 60; // 자정 넘김 (같은 분이면 0분 — <= 로 두면 24시간이 된다)

  const worked = Math.max(0, end - start - record.breakMinutes);
  const overtime = Math.max(0, worked - 8 * 60);
  let night = 0;
  for (let m = start; m < end; m++) {
    const h = Math.floor((m % 1440) / 60);
    if (h >= 22 || h < 6) night++;
  }
  return { worked, overtime, night };
}

/** 통상시급 — 월급제는 월 소정근로시간 209시간으로 나눈다 */
export const hourlyRate = (e: Employee) => (e.payType === "HOURLY" ? e.wage : e.wage / 209);

/** 간이세액표 근사치 (실제 서비스에서는 국세청 간이세액표로 바꿔야 한다) */
function approxIncomeTax(monthlyGross: number, monthlyInsurance: number, pension: number) {
  const annual = monthlyGross * 12;
  let earnedDeduction;
  if (annual <= 5_000_000) earnedDeduction = annual * 0.7;
  else if (annual <= 15_000_000) earnedDeduction = 3_500_000 + (annual - 5_000_000) * 0.4;
  else if (annual <= 45_000_000) earnedDeduction = 7_500_000 + (annual - 15_000_000) * 0.15;
  else earnedDeduction = 12_000_000 + (annual - 45_000_000) * 0.05;

  const base = annual - earnedDeduction - 1_500_000 - pension * 12 - (monthlyInsurance - pension) * 12;
  if (base <= 0) return 0;
  let tax;
  if (base <= 14_000_000) tax = base * 0.06;
  else if (base <= 50_000_000) tax = base * 0.15 - 1_260_000;
  else tax = base * 0.24 - 5_760_000;

  let credit = tax <= 1_300_000 ? tax * 0.55 : 715_000 + (tax - 1_300_000) * 0.3;
  const limit = annual <= 33_000_000 ? 740_000 : Math.max(660_000, 740_000 - (annual - 33_000_000) * 0.008);
  credit = Math.min(credit, limit) + 130_000; // 표준세액공제
  return Math.max(0, floor10((tax - credit) / 12));
}

/** 한 직원의 한 달 기록으로 급여를 계산한다 (records 는 그 직원 · 그 달 것만 넘긴다) */
export function calcPayroll(employee: Employee, records: AttendanceRecord[], size: BusinessSize): Payroll {
  let workedMinutes = 0, overtimeMinutes = 0, nightMinutes = 0;
  const weekly: Record<string, number> = {};
  for (const r of records) {
    const m = dayMinutes(r);
    workedMinutes += m.worked;
    overtimeMinutes += m.overtime;
    nightMinutes += m.night;
    const week = mondayOf(r.date);
    weekly[week] = (weekly[week] ?? 0) + m.worked;
  }

  const rate = hourlyRate(employee);
  const over5 = size === "OVER_5";
  const workedH = workedMinutes / 60, overtimeH = overtimeMinutes / 60, nightH = nightMinutes / 60;

  let basePay, weeklyHolidayPay = 0, extraPay = 0;
  if (employee.payType === "HOURLY") {
    basePay = workedH * rate;
    // 주 15시간 이상 일한 주마다 주휴수당 (주 40시간 한도)
    for (const minutes of Object.values(weekly)) {
      const h = minutes / 60;
      if (h >= 15) weeklyHolidayPay += (Math.min(h, 40) / 40) * 8 * rate;
    }
    if (over5) extraPay = (overtimeH + nightH) * rate * 0.5;
  } else {
    basePay = employee.wage; // 월급에 주휴수당 포함
    extraPay = overtimeH * rate * (over5 ? 1.5 : 1) + (over5 ? nightH * rate * 0.5 : 0);
  }
  const gross = floor10(basePay + weeklyHolidayPay + extraPay);

  let pension = 0, health = 0, longTermCare = 0, employment = 0;
  if (employee.insured) {
    pension = floor10(gross * RATES.pension);
    health = floor10(gross * RATES.health);
    longTermCare = floor10(health * RATES.longTermCare);
    employment = floor10(gross * RATES.employment);
  }
  const insurance = pension + health + longTermCare + employment;
  const incomeTax = approxIncomeTax(gross, insurance, pension);
  const localTax = floor10(incomeTax * 0.1);
  const deductions = insurance + incomeTax + localTax;

  return {
    days: records.length, workedMinutes, overtimeMinutes, nightMinutes, hourlyRate: rate,
    basePay: floor10(basePay), weeklyHolidayPay: floor10(weeklyHolidayPay), extraPay: floor10(extraPay), gross,
    pension, health, longTermCare, employment, incomeTax, localTax, deductions,
    net: gross - deductions,
  };
}
