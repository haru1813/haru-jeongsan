package com.harujeongsan.owner.domain;

import com.harujeongsan.global.security.LoginAttempts;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 사장님 — 아이디·비밀번호로 가입·로그인한다 */
@Entity
@Table(name = "owner")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Owner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "login_id", nullable = false, length = 20)
    private String loginId;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(nullable = false, length = 50)
    private String name;

    /** 숫자만 — 운영자가 승인 전에 전화해 볼 번호 */
    @Column(nullable = false, length = 20)
    private String phone;

    /** 실패 횟수·잠금·마지막 로그인 — 운영자(AdminUser)와 같은 부품 */
    @Embedded
    private LoginAttempts loginAttempts = new LoginAttempts();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 비밀번호는 이미 BCrypt 로 바꾼 해시만 받는다 */
    public Owner(String loginId, String passwordHash, String name, String phone) {
        this.loginId = loginId;
        this.passwordHash = passwordHash;
        this.name = name;
        this.phone = phone;
        this.createdAt = LocalDateTime.now();
    }
}
