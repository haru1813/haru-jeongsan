package com.harujeongsan.payroll.service;

import com.harujeongsan.attendance.domain.Attendance;
import com.harujeongsan.business.domain.BusinessSize;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.domain.PayType;
import com.harujeongsan.payroll.domain.Payroll;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 급여 계산 — frontend/src/payroll/calc.ts 를 그대로 옮긴 것.
 * ★DB 도 스프링도 모르는 순수 계산만 둔다★ — 같은 입력이면 항상 같은 결과라 단위 테스트하기 좋다.
 * (그래서 @Service 가 아니라 static 메서드만 있는 클래스)
 */
public final class PayrollCalculator {

    /** 2026년 근로자 부담 4대보험 요율 */
    static final double PENSION = 0.0475;
    static final double HEALTH = 0.03595;
    static final double LONG_TERM_CARE = 0.1314; // 건강보험료 대비
    static final double EMPLOYMENT = 0.009;

    private static final int DAY = 24 * 60;

    private PayrollCalculator() {
    }

    public record DayMinutes(int worked, int overtime, int night) {
    }

    /** 하루 기록 → 근로·연장(8시간 초과)·야간(22~06시) 분 */
    public static DayMinutes dayMinutes(Attendance record) {
        if (record.getClockOut() == null) {
            return new DayMinutes(0, 0, 0);
        }
        int start = toMinutes(record.getClockIn());
        int end = toMinutes(record.getClockOut());
        // ★< 이지 <= 가 아니다★ — 출근·퇴근을 같은 분에 누르면 0분이다.
        //   <= 로 두면 "자정 넘김" 으로 보고 24시간 근무(연장 16h·야간 8h)로 계산돼 버린다
        if (end < start) {
            end += DAY; // 자정 넘김
        }

        int worked = Math.max(0, end - start - record.getBreakMinutes());
        int overtime = Math.max(0, worked - 8 * 60);
        int night = 0;
        for (int m = start; m < end; m++) {
            int hour = (m % DAY) / 60;
            if (hour >= 22 || hour < 6) {
                night++;
            }
        }
        return new DayMinutes(worked, overtime, night);
    }

    /** 한 직원의 한 달 기록으로 급여를 계산한다 (records 는 그 직원·그 달 것만 넘긴다) */
    public static Payroll calculate(Employee employee, List<Attendance> records, BusinessSize size) {
        int workedMinutes = 0;
        int overtimeMinutes = 0;
        int nightMinutes = 0;
        Map<LocalDate, Integer> weekly = new HashMap<>(); // 주(월요일) → 그 주 근로 분
        for (Attendance r : records) {
            DayMinutes m = dayMinutes(r);
            workedMinutes += m.worked();
            overtimeMinutes += m.overtime();
            nightMinutes += m.night();
            weekly.merge(mondayOf(r.getWorkDate()), m.worked(), Integer::sum);
        }

        double rate = employee.hourlyRate();
        boolean over5 = size == BusinessSize.OVER_5;
        double workedH = workedMinutes / 60.0;
        double overtimeH = overtimeMinutes / 60.0;
        double nightH = nightMinutes / 60.0;

        double basePay;
        double weeklyHolidayPay = 0;
        double extraPay = 0;
        if (employee.getPayType() == PayType.HOURLY) {
            basePay = workedH * rate;
            // 주 15시간 이상 일한 주마다 주휴수당 (주 40시간 한도)
            for (int minutes : weekly.values()) {
                double h = minutes / 60.0;
                if (h >= 15) {
                    weeklyHolidayPay += (Math.min(h, 40) / 40) * 8 * rate;
                }
            }
            if (over5) {
                extraPay = (overtimeH + nightH) * rate * 0.5;
            }
        } else {
            basePay = employee.getWage(); // 월급에 주휴수당 포함
            extraPay = overtimeH * rate * (over5 ? 1.5 : 1) + (over5 ? nightH * rate * 0.5 : 0);
        }
        int gross = floor10(basePay + weeklyHolidayPay + extraPay);

        int pension = 0;
        int health = 0;
        int longTermCare = 0;
        int employment = 0;
        if (Boolean.TRUE.equals(employee.getInsured())) {
            pension = floor10(gross * PENSION);
            health = floor10(gross * HEALTH);
            longTermCare = floor10(health * LONG_TERM_CARE);
            employment = floor10(gross * EMPLOYMENT);
        }
        int insurance = pension + health + longTermCare + employment;
        int incomeTax = approxIncomeTax(gross, insurance, pension);
        int localTax = floor10(incomeTax * 0.1);
        int deductions = insurance + incomeTax + localTax;

        return new Payroll(records.size(), workedMinutes, overtimeMinutes, nightMinutes, rate,
                floor10(basePay), floor10(weeklyHolidayPay), floor10(extraPay), gross,
                pension, health, longTermCare, employment, incomeTax, localTax, deductions,
                gross - deductions);
    }

    /** 간이세액표 근사치 (실제 서비스에서는 국세청 간이세액표로 바꿔야 한다) */
    static int approxIncomeTax(int monthlyGross, int monthlyInsurance, int pension) {
        double annual = monthlyGross * 12.0;
        double earnedDeduction;
        if (annual <= 5_000_000) {
            earnedDeduction = annual * 0.7;
        } else if (annual <= 15_000_000) {
            earnedDeduction = 3_500_000 + (annual - 5_000_000) * 0.4;
        } else if (annual <= 45_000_000) {
            earnedDeduction = 7_500_000 + (annual - 15_000_000) * 0.15;
        } else {
            earnedDeduction = 12_000_000 + (annual - 45_000_000) * 0.05;
        }

        double base = annual - earnedDeduction - 1_500_000 - pension * 12.0 - (monthlyInsurance - pension) * 12.0;
        if (base <= 0) {
            return 0;
        }
        double tax;
        if (base <= 14_000_000) {
            tax = base * 0.06;
        } else if (base <= 50_000_000) {
            tax = base * 0.15 - 1_260_000;
        } else {
            tax = base * 0.24 - 5_760_000;
        }

        double credit = tax <= 1_300_000 ? tax * 0.55 : 715_000 + (tax - 1_300_000) * 0.3;
        double limit = annual <= 33_000_000 ? 740_000 : Math.max(660_000, 740_000 - (annual - 33_000_000) * 0.008);
        credit = Math.min(credit, limit) + 130_000; // 표준세액공제
        return Math.max(0, floor10((tax - credit) / 12));
    }

    /** 원 단위 절사 — 4대보험료·세금은 10원 미만을 버린다 */
    static int floor10(double value) {
        return (int) (Math.floor(value / 10) * 10);
    }

    public static LocalDate mondayOf(LocalDate date) {
        return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    private static int toMinutes(LocalTime time) {
        return time.getHour() * 60 + time.getMinute();
    }
}
