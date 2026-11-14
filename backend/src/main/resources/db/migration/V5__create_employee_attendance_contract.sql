-- 직원 (테이블 정의서 4번) — phone 은 숫자만 저장
CREATE TABLE employee (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    business_id BIGINT      NOT NULL,
    name        VARCHAR(50) NOT NULL,
    phone       VARCHAR(20) NOT NULL,
    pay_type    VARCHAR(10) NOT NULL,
    wage        INT         NOT NULL,
    work_days   TINYINT     NOT NULL,
    work_hours  TINYINT     NOT NULL,
    joined_on   DATE        NOT NULL,
    insured     BOOLEAN     NOT NULL,
    created_at  DATETIME    NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_employee_business_phone (business_id, phone),
    KEY idx_employee_phone (phone),
    CONSTRAINT fk_employee_business FOREIGN KEY (business_id) REFERENCES business (id)
);

-- 출퇴근 (테이블 정의서 5번) — 한 직원은 하루에 한 줄
CREATE TABLE attendance (
    id            BIGINT   NOT NULL AUTO_INCREMENT,
    business_id   BIGINT   NOT NULL,
    employee_id   BIGINT   NOT NULL,
    work_date     DATE     NOT NULL,
    clock_in      TIME     NOT NULL,
    clock_out     TIME     NULL,
    break_minutes SMALLINT NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_attendance_employee_date (employee_id, work_date),
    KEY idx_attendance_business_date (business_id, work_date),
    CONSTRAINT fk_attendance_business FOREIGN KEY (business_id) REFERENCES business (id),
    CONSTRAINT fk_attendance_employee FOREIGN KEY (employee_id) REFERENCES employee (id)
);

-- 근로계약서 (테이블 정의서 7번) — 다시 보내면 줄이 늘어난다. 상태는 가장 최근 줄
CREATE TABLE contract (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    business_id BIGINT      NOT NULL,
    employee_id BIGINT      NOT NULL,
    status      VARCHAR(10) NOT NULL,
    sent_at     DATETIME    NOT NULL,
    signed_at   DATETIME    NULL,
    PRIMARY KEY (id),
    KEY idx_contract_employee (employee_id),
    CONSTRAINT fk_contract_business FOREIGN KEY (business_id) REFERENCES business (id),
    CONSTRAINT fk_contract_employee FOREIGN KEY (employee_id) REFERENCES employee (id)
);
