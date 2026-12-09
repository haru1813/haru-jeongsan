package com.harujeongsan.contract.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;

/**
 * 사장님이 계약서마다 입력하는 칸. 나머지(시급·근무일·입사일 등)는 직원 정보에서 가져온다.
 * 끝나는 시각은 받지 않는다 — 서버가 시작 + 근로시간 + 휴게로 계산한다.
 */
public record ContractRequest(
        @NotBlank(message = "근무 장소를 입력하세요") @Size(max = 100, message = "근무 장소가 너무 길어요") String workplace,
        @NotBlank(message = "업무 내용을 입력하세요") @Size(max = 200, message = "업무 내용이 너무 길어요") String duty,
        @NotNull(message = "시작 시각을 입력하세요") @JsonFormat(pattern = "HH:mm") LocalTime startTime,
        @NotNull(message = "휴게시간을 입력하세요") @Min(value = 0, message = "휴게시간을 확인하세요") @Max(value = 240, message = "휴게시간을 확인하세요") Integer breakMinutes,
        @NotNull(message = "주휴일을 고르세요") @Pattern(regexp = "[월화수목금토일]", message = "주휴일을 고르세요") String weeklyHoliday
) {
}
