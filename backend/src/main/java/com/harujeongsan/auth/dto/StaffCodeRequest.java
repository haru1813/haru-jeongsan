package com.harujeongsan.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record StaffCodeRequest(@NotBlank(message = "휴대폰 번호를 입력하세요") String phone) {
}
