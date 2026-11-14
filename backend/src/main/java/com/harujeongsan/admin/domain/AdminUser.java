package com.harujeongsan.admin.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "admin_user")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AdminUser {

    private static final int MAX_FAILED = 5;
    private static final int LOCK_MINUTES = 30;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // AUTO_INCREMENT
    private Long id;

    @Column(name = "login_id", nullable = false, length = 50)
    private String loginId;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(name = "failed_count", nullable = false, columnDefinition = "TINYINT")
    private Integer failedCount;

    @Column(name = "locked_until")
    private LocalDateTime lockedUntil;

    @Column(name = "last_login_at")
    private LocalDateTime lastLoginAt;

    /** 비밀번호는 이미 BCrypt 로 바꾼 해시만 받는다 — 이 클래스는 원문을 모른다 */
    public AdminUser(String loginId, String passwordHash, String name) {
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.name = name;
        this.failedCount = 0;
    }

    public boolean isLocked(LocalDateTime now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }

    public void loginSucceeded(LocalDateTime now) {
        failedCount = 0;
        lockedUntil = null;
        lastLoginAt = now;
    }

    /** 5번 연속 틀리면 30분 잠그고, 횟수는 다시 0부터 */
    public void loginFailed(LocalDateTime now) {
        failedCount++;
        if (failedCount >= MAX_FAILED) {
            lockedUntil = now.plusMinutes(LOCK_MINUTES);
            failedCount = 0;
        }
    }
}
