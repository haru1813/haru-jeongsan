package com.harujeongsan.global.security;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalDateTime;
import lombok.Getter;

/**
 * 비밀번호 로그인의 "실패 횟수·잠금" 칸 묶음 — 운영자(admin_user)와 사장님(owner)이 같이 쓴다.
 * @Embeddable: 별도 테이블이 아니라, 이걸 품은 엔티티의 테이블에 칸으로 펼쳐진다.
 *   (admin_user 와 owner 둘 다 failed_count · locked_until · last_login_at 칸을 갖는다)
 * 같은 규칙을 두 엔티티에 복사해 두면 한쪽만 고치는 실수가 생긴다 → 한 곳에.
 */
@Embeddable
@Getter
public class LoginAttempts {

    private static final int MAX_FAILED = 5;
    private static final int LOCK_MINUTES = 30;

    @Column(name = "failed_count", nullable = false, columnDefinition = "TINYINT")
    private Integer failedCount = 0;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    public boolean isLocked(LocalDateTime now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }

    public void succeeded(LocalDateTime now) {
        failedCount = 0;
        lockedUntil = null;
        lastLoginAt = now;
    }

    /** 5번 연속 틀리면 30분 잠그고, 횟수는 다시 0부터 */
    public void failed(LocalDateTime now) {
        failedCount++;
        if (failedCount >= MAX_FAILED) {
            lockedUntil = now.plusMinutes(LOCK_MINUTES);
            failedCount = 0;
        }
    }
}
