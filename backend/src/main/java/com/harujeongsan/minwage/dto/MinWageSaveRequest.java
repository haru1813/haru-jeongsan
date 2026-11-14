package com.harujeongsan.minwage.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/** PUT /api/admin/min-wages/{year} 의 body — 연도는 주소에 있다 */
public record MinWageSaveRequest(
        @NotNull(message = "시급을 입력하세요")
        @Positive(message = "시급을 확인하세요")
        Integer hourlyWage
) {
}
