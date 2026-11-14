package com.harujeongsan.attendance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

/** 사장님이 직접 넣는 기록 — 사장님 화면 NewAttendance 와 같은 모양. date 는 "2026-11-14", 시각은 "09:00" */
public record AttendanceRequest(
        @NotNull(message = "직원을 고르세요") Long employeeId,
        @NotNull(message = "날짜를 입력하세요") LocalDate date,
        @NotNull(message = "출근 시각을 입력하세요") @JsonFormat(pattern = "HH:mm") LocalTime clockIn,
        @JsonFormat(pattern = "HH:mm") LocalTime clockOut,
        @NotNull(message = "휴게시간을 입력하세요") @Min(value = 0, message = "휴게시간을 확인하세요") @Max(value = 720, message = "휴게시간을 확인하세요") Integer breakMinutes
) {
}
