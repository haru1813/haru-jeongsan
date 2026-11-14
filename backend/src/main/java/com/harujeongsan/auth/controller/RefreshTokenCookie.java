package com.harujeongsan.auth.controller;

import java.time.Duration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * refresh token 쿠키 만들기.
 *   HttpOnly        — 자바스크립트가 못 읽는다 (XSS 로 훔쳐갈 수 없다)
 *   Path=/api/auth  — refresh·로그아웃 요청에만 붙는다 (다른 API 요청엔 안 실린다)
 *   SameSite=Strict — 다른 사이트에서 시작된 요청엔 안 붙는다 (CSRF 방지)
 *   Secure          — https 에서만 (로컬 http 개발 땐 false)
 */
@Component
public class RefreshTokenCookie {

    public static final String NAME = "hj_refresh";

    @Value("${jwt.refresh-token-days}")
    private long refreshTokenDays;

    @Value("${jwt.refresh-cookie-secure}")
    private boolean secure;

    public String create(String refreshToken) {
        return build(refreshToken, Duration.ofDays(refreshTokenDays));
    }

    /** 같은 이름·경로로 수명 0 짜리를 보내면 브라우저가 지운다 */
    public String clear() {
        return build("", Duration.ZERO);
    }

    private String build(String value, Duration maxAge) {
        return ResponseCookie.from(NAME, value)
                .httpOnly(true)
                .secure(secure)
                .sameSite("Strict")
                .path("/api/auth")
                .maxAge(maxAge)
                .build()
                .toString();
    }
}
