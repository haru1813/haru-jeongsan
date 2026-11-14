package com.harujeongsan.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 사장님 회원가입.
 * 아이디: 영문 소문자·숫자·밑줄 4~20자 / 비밀번호: 영문+숫자 섞어서 8~64자
 */
public record OwnerSignupRequest(
        @NotBlank(message = "아이디를 입력하세요")
        @Pattern(regexp = "^[A-Za-z0-9_]{4,20}$", message = "아이디는 영문·숫자·밑줄 4~20자")
        String loginId,

        @NotBlank(message = "비밀번호를 입력하세요")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,64}$", message = "비밀번호는 영문과 숫자를 섞어 8자 이상")
        String password,

        @NotBlank(message = "이름을 입력하세요") @Size(max = 50, message = "이름이 너무 길어요")
        String name,

        @NotBlank(message = "연락처를 입력하세요")
        String phone
) {
}
