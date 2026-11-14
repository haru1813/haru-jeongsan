package com.harujeongsan.admin.dto;

/** 화면은 accessToken 을 보관했다가 이후 요청마다 Authorization: Bearer 헤더에 붙인다 */
public record LoginResponse(String accessToken, String loginId, String name) {
}
