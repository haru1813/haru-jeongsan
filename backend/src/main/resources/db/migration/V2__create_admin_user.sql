-- 운영자 계정 (테이블 정의서 9번) — 사장님(owner)과 일부러 나눈다
CREATE TABLE admin_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    login_id      VARCHAR(50)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    name          VARCHAR(50)  NOT NULL,
    failed_count  TINYINT      NOT NULL DEFAULT 0,
    locked_until  DATETIME     NULL,
    last_login_at DATETIME     NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_admin_user_login_id (login_id)
);
