package com.harujeongsan.minwage.dto;

import com.harujeongsan.minwage.domain.MinWage;

public record MinWageResponse(Integer year, Integer hourlyWage) {

    public static MinWageResponse from(MinWage minWage) {
        return new MinWageResponse(minWage.getYear(), minWage.getHourlyWage());
    }
}
