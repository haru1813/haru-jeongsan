package com.harujeongsan.contract.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.harujeongsan.business.domain.Business;
import com.harujeongsan.business.domain.BusinessSize;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.employee.domain.PayType;
import com.harujeongsan.global.exception.BusinessException;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.http.HttpStatus;

/**
 * 근로계약서 내용 — 근로기준법 제17조 · 시행령 제8조의 필수 항목.
 *   근로개시일 · 취업 장소 · 업무 · 소정근로시간 · 휴게 · 주휴일 · 임금(방식·금액·지급일) · 연차 · 사회보험
 *
 * ★보내는 순간의 값을 그대로 얼린다★ 나중에 직원 정보(시급 등)를 고쳐도 이미 보낸 계약서는 바뀌지 않는다.
 * 사업장 이름·직원 이름까지 넣는 이유도 같다 — 계약서는 "그때 그 내용" 이어야 증빙이 된다.
 */
public record ContractTerms(
        String businessName,
        BusinessSize businessSize,   // 5인 미만이면 연차 조항이 다르다 (근로기준법 제11조)
        String employeeName,
        LocalDate startDate,
        String workplace,
        String duty,
        int workDays,
        int workHours,
        @JsonFormat(pattern = "HH:mm") LocalTime startTime,
        @JsonFormat(pattern = "HH:mm") LocalTime endTime,
        int breakMinutes,
        String weeklyHoliday,        // "일" — 주휴일 요일
        PayType payType,
        int wage,
        int payday,
        boolean insured
) {

    /**
     * 사장님이 입력한 칸 + 직원·사업장 정보로 계약 내용을 만든다.
     * 끝나는 시각은 입력받지 않고 계산한다 — 시작 + 근로시간 + 휴게 (세 값이 서로 어긋날 수 없게)
     */
    public static ContractTerms draft(Business business, Employee employee, String workplace, String duty,
                                      LocalTime startTime, int breakMinutes, String weeklyHoliday) {
        int workHours = employee.getWorkHours();
        int minBreak = minBreakMinutes(workHours);
        if (breakMinutes < minBreak) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "하루 %d시간 근무면 휴게시간을 %d분 이상 줘야 해요 (근로기준법 제54조)".formatted(workHours, minBreak));
        }
        if (employee.getWorkDays() >= 7) {
            throw new BusinessException(HttpStatus.BAD_REQUEST,
                    "주 7일 근무로는 주휴일을 줄 수 없어요. 직원 정보에서 근무일을 고쳐 주세요 (근로기준법 제55조)");
        }
        return new ContractTerms(
                business.getName(),
                business.getSize(),
                employee.getName(),
                employee.getJoinedOn(),
                workplace.trim(),
                duty.trim(),
                employee.getWorkDays(),
                workHours,
                startTime,
                startTime.plusHours(workHours).plusMinutes(breakMinutes),
                breakMinutes,
                weeklyHoliday,
                employee.getPayType(),
                employee.getWage(),
                business.getPayday(),
                employee.getInsured());
    }

    /** 근로기준법 제54조 — 4시간이면 30분, 8시간이면 1시간 이상 */
    public static int minBreakMinutes(int workHours) {
        return workHours >= 8 ? 60 : workHours >= 4 ? 30 : 0;
    }
}
