package com.harujeongsan.attendance.domain;

import com.harujeongsan.global.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalTime;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

/** 출퇴근 — 한 직원은 하루에 한 줄 (UNIQUE employee_id + work_date) */
@Entity
@Table(name = "attendance")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_id", nullable = false)
    private Long businessId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "clock_in", nullable = false)
    private LocalTime clockIn;

    /** null = 아직 근무 중 */
    @Column(name = "clock_out")
    private LocalTime clockOut;

    @Column(name = "break_minutes", nullable = false, columnDefinition = "SMALLINT")
    private Integer breakMinutes;

    public Attendance(Long businessId, Long employeeId, LocalDate workDate,
                      LocalTime clockIn, LocalTime clockOut, int breakMinutes) {
        this.businessId = businessId;
        this.employeeId = employeeId;
        this.workDate = workDate;
        this.clockIn = clockIn;
        this.clockOut = clockOut;
        this.breakMinutes = breakMinutes;
    }

    public boolean isWorking() {
        return clockOut == null;
    }

    public void clockOut(LocalTime time) {
        if (!isWorking()) {
            throw new BusinessException(HttpStatus.CONFLICT, "오늘은 이미 퇴근했어요");
        }
        this.clockOut = time;
    }
}
