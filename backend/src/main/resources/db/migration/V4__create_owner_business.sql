-- 사장님 (테이블 정의서 1번) — 아이디·비밀번호 로그인. 잠금 칸은 운영자(admin_user)와 같은 규칙
CREATE TABLE owner (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    login_id      VARCHAR(20)  NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    name          VARCHAR(50)  NOT NULL,
    phone         VARCHAR(20)  NOT NULL,
    failed_count  TINYINT      NOT NULL DEFAULT 0,
    locked_until  DATETIME     NULL,
    last_login_at DATETIME     NULL,
    created_at    DATETIME     NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_owner_login_id (login_id)
);

-- 사업장 (테이블 정의서 2번) — 지금 화면 기준 사장님 1명 = 사업장 1개
CREATE TABLE business (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    owner_id        BIGINT       NOT NULL,
    name            VARCHAR(100) NOT NULL,
    size            VARCHAR(10)  NOT NULL,
    payday          TINYINT      NOT NULL,
    approval_status VARCHAR(10)  NOT NULL,
    approved_at     DATETIME     NULL,
    reject_reason   VARCHAR(200) NULL,
    created_at      DATETIME     NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_business_owner (owner_id),
    KEY idx_business_status (approval_status, created_at),
    CONSTRAINT fk_business_owner FOREIGN KEY (owner_id) REFERENCES owner (id)
);
