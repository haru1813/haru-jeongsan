package com.harujeongsan.auth.service;

import com.harujeongsan.global.security.LoginUser;

/**
 * 로그인·refresh 결과.
 *   accessToken  → 응답 body 로 (화면이 Authorization 헤더에 붙인다)
 *   refreshToken → httpOnly 쿠키로 (자바스크립트가 읽을 수 없다)
 */
public record IssuedTokens(String accessToken, String refreshToken, LoginUser user) {
}
