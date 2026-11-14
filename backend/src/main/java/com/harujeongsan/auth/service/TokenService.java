package com.harujeongsan.auth.service;

import com.harujeongsan.auth.domain.RefreshToken;
import com.harujeongsan.auth.repository.RefreshTokenRepository;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.JwtProvider;
import com.harujeongsan.global.security.LoginUser;
import com.harujeongsan.global.security.SecureTokens;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * access token + refresh token 발급·교체·폐기. 운영자·사장님·직원이 전부 이걸 쓴다.
 *
 * ★회전(rotation)★ — refresh 할 때마다 쓴 refresh token 은 지우고 새로 준다.
 *   훔친 refresh token 은 한 번 쓰이면 끝이고, 진짜 주인이 다음에 refresh 하면 401 이 나서 이상을 알 수 있다.
 */
@Service
@RequiredArgsConstructor
public class TokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProvider jwtProvider;

    @Value("${jwt.refresh-token-days}")
    private long refreshTokenDays;

    @Transactional
    public IssuedTokens issue(LoginUser user) {
        String refreshToken = SecureTokens.randomUrlSafe(32);
        LocalDateTime expiresAt = LocalDateTime.now().plusDays(refreshTokenDays);
        refreshTokenRepository.save(new RefreshToken(user, SecureTokens.sha256Hex(refreshToken), expiresAt));
        return new IssuedTokens(jwtProvider.createAccessToken(user), refreshToken, user);
    }

    /** 쓴 refresh token 은 지우고 새 한 쌍을 준다 */
    @Transactional(noRollbackFor = BusinessException.class)
    public IssuedTokens refresh(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "다시 로그인하세요");
        }
        RefreshToken saved = refreshTokenRepository.findByTokenHash(SecureTokens.sha256Hex(refreshToken))
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "다시 로그인하세요"));

        refreshTokenRepository.delete(saved); // 만료됐어도 지운다 (그래서 noRollbackFor)
        if (saved.isExpired(LocalDateTime.now())) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "로그인이 만료됐습니다. 다시 로그인하세요");
        }
        return issue(saved.toLoginUser());
    }

    /** 로그아웃 — 이 기기의 refresh token 만 지운다. access token 은 최대 15분 더 살아 있다 */
    @Transactional
    public void revoke(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return;
        }
        refreshTokenRepository.findByTokenHash(SecureTokens.sha256Hex(refreshToken))
                .ifPresent(refreshTokenRepository::delete);
    }

    /** 그 사람의 모든 기기에서 로그아웃 */
    @Transactional
    public void revokeAll(LoginUser user) {
        refreshTokenRepository.deleteByRoleAndSubjectId(user.role(), user.id());
    }
}
