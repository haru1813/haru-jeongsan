-- 근로계약서에 "무엇에 서명했는지" 를 남긴다.
--   terms      = 보낸 순간의 계약 조건 (JSON 문자열 그대로)
--   terms_hash = terms 의 SHA-256 — 나중에 한 글자라도 바뀌면 해시가 달라져서 드러난다
--   link_*     = 문자 링크 (payslip 과 같은 방식: 원문 토큰은 문자에만, DB 에는 해시만)
--   signed_*   = 서명 증빙 (누가 · 어디서 · 무엇으로)
-- V8 이전에 만든 줄은 내용이 없어서 NULL 을 허용한다 (개발 중 테스트 데이터)
ALTER TABLE contract
    ADD COLUMN terms             TEXT         NULL,
    ADD COLUMN terms_hash        CHAR(64)     NULL,
    ADD COLUMN link_token        CHAR(64)     NULL,
    ADD COLUMN link_expires_at   DATETIME     NULL,
    ADD COLUMN viewed_at         DATETIME     NULL,
    ADD COLUMN signed_name       VARCHAR(50)  NULL,
    ADD COLUMN signed_ip         VARCHAR(45)  NULL,
    ADD COLUMN signed_user_agent VARCHAR(255) NULL,
    ADD UNIQUE KEY uk_contract_link_token (link_token);
