package com.harujeongsan.employee.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employee")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Employee {

    /** 월급제 통상시급 계산용 — 주 40시간 + 주휴 8시간 기준 월 소정근로시간 */
    private static final double MONTHLY_STANDARD_HOURS = 209;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(nullable = false, length = 50)
    private String name;

    /** 숫자만 (Phones.normalize) */
    @Column(nullable = false, length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "pay_type", nullable = false, columnDefinition = "VARCHAR(10)")
    private PayType payType;

    /** 시급제면 시급, 월급제면 월급 */
    @Column(nullable = false)
    private Integer wage;

    @Column(name = "work_days", nullable = false, columnDefinition = "TINYINT")
    private Integer workDays;

    @Column(name = "work_hours", nullable = false, columnDefinition = "TINYINT")
    private Integer workHours;

    @Column(name = "joined_on", nullable = false)
    private LocalDate joinedOn;

    @Column(nullable = false)
    private Boolean insured;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /** 칸이 많아서 생성자 대신 빌더 — Employee.builder().name("..").wage(..).build() */
    @Builder
    private Employee(Long businessId, String name, String phone, PayType payType, Integer wage,
                     Integer workDays, Integer workHours, LocalDate joinedOn, Boolean insured) {
        this.businessId = businessId;
        this.name = name;
        this.phone = phone;
        this.payType = payType;
        this.wage = wage;
        this.workDays = workDays;
        this.workHours = workHours;
        this.joinedOn = joinedOn;
        this.insured = insured;
        this.createdAt = LocalDateTime.now();
    }

    /** 통상시급 — 최저임금 비교·수당 계산의 기준 */
    public double hourlyRate() {
        return payType == PayType.HOURLY ? wage : wage / MONTHLY_STANDARD_HOURS;
    }

    /** 월 소정근로시간 (대략) — 60시간 이상이면 4대보험 가입 대상 */
    public double monthlyHours() {
        return workDays * workHours * 52 / 12.0;
    }
}
