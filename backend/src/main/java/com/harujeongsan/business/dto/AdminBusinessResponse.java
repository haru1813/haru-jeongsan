package com.harujeongsan.business.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.harujeongsan.business.domain.ApprovalStatus;
import com.harujeongsan.business.domain.BusinessSize;
import java.time.LocalDateTime;

/** 관리자 화면 admin/src/api/types.ts 의 AdminBusiness 와 같은 모양 */
public record AdminBusinessResponse(
        Long id,
        String name,
        String ownerName,
        String ownerPhone,
        BusinessSize size,
        Integer payday,
        ApprovalStatus status,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm") LocalDateTime appliedAt,
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm") LocalDateTime approvedAt,
        String rejectReason,
        Long employeeCount,
        Long payslipsSentThisMonth
) {
}
