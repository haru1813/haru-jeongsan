-- 직원 휴대폰 인증번호 (테이블 정의서 8번)
--   attempts : 6자리 번호는 100만 가지뿐 — 틀린 횟수를 세서 5번이면 그 번호를 버린다
--   created_at : 한 번호로 1시간에 5번까지만 발송 (문자 요금 폭탄 방지)
CREATE TABLE phone_verification (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    phone      VARCHAR(20) NOT NULL,
    code_hash  CHAR(64)    NOT NULL,
    expires_at DATETIME    NOT NULL,
    used       BOOLEAN     NOT NULL,
    attempts   TINYINT     NOT NULL DEFAULT 0,
    created_at DATETIME    NOT NULL,
    PRIMARY KEY (id),
    KEY idx_phone_verification_phone (phone, created_at)
);
