package com.harujeongsan.business.dto;

import com.harujeongsan.business.domain.BusinessSize;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 사업장 등록 — 사장님 연락처는 회원가입 때 받는다 */
public record BusinessRegisterRequest(
        @NotBlank(message = "사업장 이름을 입력하세요") @Size(max = 100, message = "사업장 이름이 너무 길어요") String name,
        @NotNull(message = "규모를 고르세요") BusinessSize size,
        @NotNull(message = "급여일을 입력하세요") @Min(value = 1, message = "급여일은 1~31일") @Max(value = 31, message = "급여일은 1~31일") Integer payday
) {
}
