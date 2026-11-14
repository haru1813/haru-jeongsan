package com.harujeongsan.employee.dto;

import com.harujeongsan.employee.domain.PayType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** 사장님 화면 NewEmployee 와 같은 모양 */
public record EmployeeRequest(
        @NotBlank(message = "이름을 입력하세요") @Size(max = 50, message = "이름이 너무 길어요") String name,
        @NotBlank(message = "휴대폰 번호를 입력하세요") String phone,
        @NotNull(message = "급여 방식을 고르세요") PayType payType,
        @NotNull(message = "급여를 입력하세요") @Positive(message = "급여를 확인하세요") Integer wage,
        @NotNull(message = "주 근무일을 입력하세요") @Min(value = 1, message = "주 근무일은 1~7일") @Max(value = 7, message = "주 근무일은 1~7일") Integer workDays,
        @NotNull(message = "하루 근무시간을 입력하세요") @Min(value = 1, message = "하루 근무시간은 1~24시간") @Max(value = 24, message = "하루 근무시간은 1~24시간") Integer workHours,
        @NotNull(message = "입사일을 입력하세요") LocalDate joinedOn,
        @NotNull(message = "4대보험 가입 여부를 고르세요") Boolean insured
) {
}
