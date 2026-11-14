package com.harujeongsan.global.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

/**
 * 추측할 수 없는 값 만들기 + 해시.
 * java.util.Random 은 다음 값을 예측할 수 있어서 보안용으로 쓰면 안 된다 → SecureRandom
 */
public final class SecureTokens {

    private static final SecureRandom RANDOM = new SecureRandom();

    private SecureTokens() {
    }

    /** refresh token 등 — URL·쿠키에 넣어도 안전한 문자만 */
    public static String randomUrlSafe(int bytes) {
        byte[] buf = new byte[bytes];
        RANDOM.nextBytes(buf);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(buf);
    }

    /** 명세서 링크 토큰 — 64자 16진수 (payslip.link_token CHAR(64)) */
    public static String randomHex64() {
        byte[] buf = new byte[32];
        RANDOM.nextBytes(buf);
        return HexFormat.of().formatHex(buf);
    }

    /** 인증번호 — 000000 ~ 999999 */
    public static String randomDigits6() {
        return String.format("%06d", RANDOM.nextInt(1_000_000));
    }

    /** DB 에는 원문 대신 이 값을 저장한다 — DB 가 털려도 원문 토큰·인증번호는 모른다 */
    public static String sha256Hex(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
