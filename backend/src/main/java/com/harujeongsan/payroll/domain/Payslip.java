package com.harujeongsan.payroll.domain;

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

/**
 * 보낸 급여명세서 — ★보낸 그 순간의 금액을 그대로 남긴다★
 * 나중에 출퇴근 기록을 고쳐도 이미 교부한 명세서 금액은 바뀌면 안 된다 (근로기준법 제48조② 교부 증빙).
 */
@Entity
@Table(name = "payslip")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Payslip {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    /** "2026-11" */
    @Column(name = "pay_month", nullable = false, columnDefinition = "CHAR(7)")
    private String payMonth;

    @Column(name = "worked_minutes", nullable = false)
    private Integer workedMinutes;
    @Column(name = "overtime_minutes", nullable = false)
    private Integer overtimeMinutes;
    @Column(name = "night_minutes", nullable = false)
    private Integer nightMinutes;
    @Column(name = "base_pay", nullable = false)
    private Integer basePay;
    @Column(name = "weekly_holiday_pay", nullable = false)
    private Integer weeklyHolidayPay;
    @Column(name = "extra_pay", nullable = false)
    private Integer extraPay;
    @Column(nullable = false)
    private Integer gross;
    @Column(nullable = false)
    private Integer pension;
    @Column(nullable = false)
    private Integer health;
    @Column(name = "long_term_care", nullable = false)
    private Integer longTermCare;
    @Column(nullable = false)
    private Integer employment;
    @Column(name = "income_tax", nullable = false)
    private Integer incomeTax;
    @Column(name = "local_tax", nullable = false)
    private Integer localTax;
    @Column(nullable = false)
    private Integer deductions;
    @Column(nullable = false)
    private Integer net;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    /** 직원이 처음 열어본 시각 — "받았다" 는 증거 */
    @Column(name = "viewed_at")
    private LocalDateTime viewedAt;

    /** 알림톡 링크에 넣을 추측 불가 토큰 (링크 열람 API 는 다음 단계) */
    @Column(name = "link_token", nullable = false, columnDefinition = "CHAR(64)")
    private String linkToken;

    @Column(name = "link_expires_at", nullable = false)
    private LocalDateTime linkExpiresAt;

    public Payslip(Long businessId, Long employeeId, String payMonth, Payroll p,
                   LocalDateTime now, String linkToken, LocalDateTime linkExpiresAt) {
        this.businessId = businessId;
        this.employeeId = employeeId;
        this.payMonth = payMonth;
        this.workedMinutes = p.workedMinutes();
        this.overtimeMinutes = p.overtimeMinutes();
        this.nightMinutes = p.nightMinutes();
        this.basePay = p.basePay();
        this.weeklyHolidayPay = p.weeklyHolidayPay();
        this.extraPay = p.extraPay();
        this.gross = p.gross();
        this.pension = p.pension();
        this.health = p.health();
        this.longTermCare = p.longTermCare();
        this.employment = p.employment();
        this.incomeTax = p.incomeTax();
        this.localTax = p.localTax();
        this.deductions = p.deductions();
        this.net = p.net();
        this.sentAt = now;
        this.linkToken = linkToken;
        this.linkExpiresAt = linkExpiresAt;
    }

    /** 처음 열었을 때만 기록 — 두 번째부터는 그대로 */
    public void markViewed(LocalDateTime now) {
        if (viewedAt == null) {
            viewedAt = now;
        }
    }

    /** 저장된 금액으로 Payroll 을 다시 만든다. days·hourlyRate 는 금액이 아니라 지금 값으로 채운다 */
    public Payroll toPayroll(int days, double hourlyRate) {
        return new Payroll(days, workedMinutes, overtimeMinutes, nightMinutes, hourlyRate,
                basePay, weeklyHolidayPay, extraPay, gross,
                pension, health, longTermCare, employment, incomeTax, localTax, deductions, net);
    }
}
