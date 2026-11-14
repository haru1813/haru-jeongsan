package com.harujeongsan.staff.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.harujeongsan.contract.domain.ContractStatus;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** 사장님 화면 코드 frontend/src/staff/staffApi.ts 의 StaffHome 과 같은 모양 */
public record StaffHomeResponse(
        String businessName,
        String name,
        ContractStatus contractStatus,
        Today today,
        List<Day> week,
        int weekMinutes,
        PayslipStatus payslip
) {

    public record Today(
            @JsonFormat(pattern = "HH:mm") LocalTime clockIn,
            @JsonFormat(pattern = "HH:mm") LocalTime clockOut) {
    }

    public record Day(LocalDate date, String dow, int minutes, boolean working) {
    }

    public record PayslipStatus(String month, boolean sent) {
    }
}
