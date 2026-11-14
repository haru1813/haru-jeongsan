package com.harujeongsan.global.security;

import com.harujeongsan.global.exception.BusinessException;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 아이디·비밀번호 로그인의 공통 순서 — 운영자·사장님 로그인이 같이 쓴다.
 *   ① 잠겨 있나 → ② 비밀번호 맞나 → ③ 실패면 횟수 +1 / 성공이면 초기화
 * ★부르는 쪽 트랜잭션은 noRollbackFor = BusinessException.class 여야 한다★ (실패 횟수가 저장되도록)
 */
@Component
@RequiredArgsConstructor
public class PasswordLogin {

    /** 없는 아이디·틀린 비밀번호 같은 문구 — 어떤 아이디가 있는지 알아내지 못하게 */
    public static final String FAILED = "아이디 또는 비밀번호가 맞지 않습니다";

    private final PasswordEncoder passwordEncoder;

    public void check(LoginAttempts attempts, String passwordHash, String rawPassword) {
        LocalDateTime now = LocalDateTime.now();
        if (attempts.isLocked(now)) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "로그인을 여러 번 실패해 잠겼습니다. 30분 뒤 다시 시도하세요");
        }
        // BCrypt 는 같은 비밀번호도 매번 다른 해시가 나온다 → == 비교가 아니라 matches() 로만 비교
        if (!passwordEncoder.matches(rawPassword, passwordHash)) {
            attempts.failed(now);
            throw new BusinessException(HttpStatus.UNAUTHORIZED, FAILED);
        }
        attempts.succeeded(now);
    }

    public static BusinessException notFound() {
        return new BusinessException(HttpStatus.UNAUTHORIZED, FAILED);
    }
}
