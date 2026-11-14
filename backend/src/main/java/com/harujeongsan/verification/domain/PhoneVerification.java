package com.harujeongsan.verification.domain;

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

/** 직원 휴대폰 인증번호 — 원문은 문자로만 나가고 DB 에는 해시만 */
@Entity
@Table(name = "phone_verification")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PhoneVerification {

    public static final int MAX_ATTEMPTS = 5;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "code_hash", nullable = false, columnDefinition = "CHAR(64)")
    private String codeHash;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private Boolean used;

    @Column(nullable = false, columnDefinition = "TINYINT")
    private Integer attempts;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public PhoneVerification(String phone, String codeHash, LocalDateTime now, int validMinutes) {
        this.phone = phone;
        this.codeHash = codeHash;
        this.createdAt = now;
        this.expiresAt = now.plusMinutes(validMinutes);
        this.used = false;
        this.attempts = 0;
    }

    public boolean isUsable(LocalDateTime now) {
        return !used && expiresAt.isAfter(now) && attempts < MAX_ATTEMPTS;
    }

    /** 틀릴 때마다 +1 — 5번 틀리면 isUsable() 이 false 가 되어 새 번호를 받아야 한다 */
    public void failed() {
        attempts++;
    }

    /** 맞으면 바로 못 쓰게 — 같은 번호로 두 번 로그인할 수 없다 */
    public void use() {
        used = true;
    }
}
