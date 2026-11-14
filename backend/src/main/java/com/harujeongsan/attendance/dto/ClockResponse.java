package com.harujeongsan.attendance.dto;

/** 지금 시각으로 찍은 결과 — IN(출근) / OUT(퇴근) */
public record ClockResponse(String result) {
}
