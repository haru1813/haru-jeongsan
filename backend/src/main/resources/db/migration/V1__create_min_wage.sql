-- 연도별 최저시급 (테이블 정의서 3번)
-- Flyway 규칙: 한번 실행된 V 파일은 절대 고치지 않는다. 바꿀 게 생기면 V2__ 파일을 새로 만든다.
CREATE TABLE min_wage (
    year        SMALLINT NOT NULL,
    hourly_wage INT      NOT NULL,
    PRIMARY KEY (year)
);

INSERT INTO min_wage (year, hourly_wage) VALUES (2025, 10030), (2026, 10320);
