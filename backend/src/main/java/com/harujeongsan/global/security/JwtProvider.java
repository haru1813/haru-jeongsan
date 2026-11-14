package com.harujeongsan.global.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * access token(JWT) 만들기·검사하기.
 * 토큰 = 헤더.내용.서명 — 내용은 누구나 base64 로 풀어 볼 수 있다. ★비밀 정보는 넣지 않는다★
 * 서명은 secret 을 아는 서버만 만들 수 있어서, 내용을 고치면 서명이 안 맞아 거부된다.
 *
 * access token 은 짧게(15분) — 서버가 기억하지 않아서 중간에 취소할 수 없기 때문이다.
 * 오래 로그인을 유지하는 건 DB 에 저장하는 refresh token 이 맡는다 (auth 도메인).
 */
@Component
public class JwtProvider {

    private final SecretKey key;
    private final Duration accessTokenValidity;

    public JwtProvider(@Value("${jwt.secret}") String secret,
                       @Value("${jwt.access-token-minutes}") long accessTokenMinutes) {
        if (secret.length() < 32) {
            throw new IllegalStateException(".env 의 JWT_SECRET 은 32자 이상이어야 합니다");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenValidity = Duration.ofMinutes(accessTokenMinutes);
    }

    public String createAccessToken(LoginUser user) {
        Date now = new Date();
        return Jwts.builder()
                .subject(String.valueOf(user.id()))   // 누구인가
                .claim("role", user.role().name())    // 무엇을 할 수 있나 (인가에 쓴다)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessTokenValidity.toMillis()))
                .signWith(key)
                .compact();
    }

    /** 서명이 틀리거나 만료됐으면 JwtException 을 던진다 */
    public LoginUser parse(String token) throws JwtException {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return new LoginUser(Long.valueOf(claims.getSubject()), Role.valueOf(claims.get("role", String.class)));
    }
}
