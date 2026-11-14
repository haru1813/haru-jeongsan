package com.harujeongsan.auth.dto;

import com.harujeongsan.global.security.Role;

/** refresh·직원 로그인 응답 — role 을 보고 화면이 어디로 갈지 정한다 */
public record AccessTokenResponse(String accessToken, Role role) {
}
