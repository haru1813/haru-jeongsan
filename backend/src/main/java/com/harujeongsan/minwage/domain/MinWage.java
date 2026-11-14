package com.harujeongsan.minwage.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "min_wage")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA 전용 — 밖에서 빈 객체를 못 만들게
public class MinWage {

    /** 연도가 곧 PK — 자동 증가 아님 */
    @Id
    @Column(columnDefinition = "SMALLINT")
    private Integer year;

    @Column(name = "hourly_wage", nullable = false)
    private Integer hourlyWage;

    public MinWage(Integer year, Integer hourlyWage) {
        this.year = year;
        this.hourlyWage = hourlyWage;
    }

    /** setter 대신 이름 있는 메서드로만 바꾼다 */
    public void changeHourlyWage(Integer hourlyWage) {
        this.hourlyWage = hourlyWage;
    }
}
