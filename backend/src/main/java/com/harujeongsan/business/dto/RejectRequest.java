package com.harujeongsan.business.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectRequest(
        @NotBlank(message = "반려 사유를 입력하세요") @Size(max = 200, message = "반려 사유는 200자까지") String reason
) {
}
