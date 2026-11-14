package com.harujeongsan.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record StaffVerifyRequest(
        @NotBlank(message = "휴대폰 번호를 입력하세요") String phone,
        @NotBlank(message = "인증번호를 입력하세요") String code
) {
}
