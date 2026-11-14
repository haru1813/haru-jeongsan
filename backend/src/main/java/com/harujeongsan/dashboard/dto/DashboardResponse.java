package com.harujeongsan.dashboard.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalTime;
import java.util.List;

/** 사장님 화면 frontend/src/dashboard/types.ts 와 같은 모양 */
public record DashboardResponse(
        String month,
        int employeeCount,
        int laborCost,
        int unsignedContracts,
        int payslipsSent,
        List<Todo> todos,
        List<TodayAttendance> todayAttendance,
        List<ScheduleItem> schedule
) {

    /** 할 일 위험도: 법 위반 > 법적 의무 > 진행 중 > 일반 업무 (선언 순서 = 정렬 순서) */
    public enum TodoLevel {
        VIOLATION,
        DUTY,
        PENDING,
        TASK
    }

    /** law 가 없으면 JSON 에서 아예 뺀다 (화면 타입이 law?: string) */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record Todo(TodoLevel level, String text, String law, String link) {
    }

    public record TodayAttendance(
            String name,
            @JsonFormat(pattern = "HH:mm") LocalTime clockIn,
            @JsonFormat(pattern = "HH:mm") LocalTime clockOut) {
    }

    public record ScheduleItem(String name, String date, long daysLeft) {
    }
}
