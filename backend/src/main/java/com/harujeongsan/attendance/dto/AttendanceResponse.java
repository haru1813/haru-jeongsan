package com.harujeongsan.attendance.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.harujeongsan.attendance.domain.Attendance;
import java.time.LocalDate;
import java.time.LocalTime;

/** 사장님 화면 AttendanceRecord 와 같은 모양 */
public record AttendanceResponse(
        Long id,
        Long employeeId,
        LocalDate date,
        @JsonFormat(pattern = "HH:mm") LocalTime clockIn,
        @JsonFormat(pattern = "HH:mm") LocalTime clockOut,
        Integer breakMinutes
) {

    public static AttendanceResponse from(Attendance a) {
        return new AttendanceResponse(a.getId(), a.getEmployeeId(), a.getWorkDate(),
                a.getClockIn(), a.getClockOut(), a.getBreakMinutes());
    }
}
