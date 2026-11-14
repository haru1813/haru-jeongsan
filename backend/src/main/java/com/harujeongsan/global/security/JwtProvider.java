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
 * JWT 만들기·검사하기.
 * 토큰 = 헤더.내용.서명 — 내용은 누구나 base64 로 풀어 볼 수 있다. ★비밀 정보는 넣지 않는다★
 * 서명은 secret 을 아는 서버만 만들 수 있어서, 내용을 고치면 서명이 안 맞아 거부된다.
 */
@Component
public class JwtProvider {

    public static final String ROLE_ADMIN = "ADMIN";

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

    public String createAdminToken(String loginId) {
        Date now = new Date();
        return Jwts.builder()
                .subject(loginId)                 // 누구인가
                .claim("role", ROLE_ADMIN)        // 무엇을 할 수 있나 (인가에 쓴다)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + accessTokenValidity.toMillis()))
                .signWith(key)
                .compact();
    }

    /** 서명이 틀리거나 만료됐으면 JwtException 을 던진다 */
    public Claims parse(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
