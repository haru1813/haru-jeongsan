package com.harujeongsan.payroll.dto;

import com.harujeongsan.business.domain.BusinessSize;

/** 문자 링크로 연 명세서 — 직원이 로그인 없이 보는 화면이라 명세서에 필요한 것만 담는다 */
public record PublicPayslipResponse(
        String businessName,
        int payday,
        BusinessSize size,
        String month,
        PayrollRowResponse row
) {
}
