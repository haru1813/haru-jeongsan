-- refresh token — 원문은 쿠키에만, DB 에는 SHA-256 해시만 둔다
-- 운영자·사장님·직원 셋이 같이 쓰므로 (role, subject_id) 로 누구 것인지 적는다 (FK 없음)
CREATE TABLE refresh_token (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    role       VARCHAR(10) NOT NULL,
    subject_id BIGINT      NOT NULL,
    token_hash CHAR(64)    NOT NULL,
    expires_at DATETIME    NOT NULL,
    created_at DATETIME    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_refresh_token_hash (token_hash),
    KEY idx_refresh_token_subject (role, subject_id)
);
