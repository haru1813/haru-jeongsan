package com.harujeongsan.business.dto;

import com.harujeongsan.business.domain.ApprovalStatus;
import com.harujeongsan.business.domain.Business;
import com.harujeongsan.business.domain.BusinessSize;

/**
 * 사장님 화면 frontend/src/business/types.ts 의 Business + 승인 상태.
 * minWage 는 칸이 아니라 min_wage 테이블에서 올해 값을 찾아 붙인다 (없으면 null)
 */
public record BusinessResponse(
        String name,
        BusinessSize size,
        Integer payday,
        Integer minWage,
        ApprovalStatus status,
        String rejectReason
) {

    public static BusinessResponse of(Business business, Integer minWage) {
        return new BusinessResponse(business.getName(), business.getSize(), business.getPayday(), minWage,
                business.getApprovalStatus(), business.getRejectReason());
    }
}
