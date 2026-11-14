package com.harujeongsan.business.repository;

import com.harujeongsan.business.domain.ApprovalStatus;
import com.harujeongsan.business.dto.AdminBusinessResponse;
import java.util.List;

public interface BusinessRepositoryCustom {

    /** 관리자 고객사 목록 — status·keyword 는 null 이면 조건에서 빠진다 */
    List<AdminBusinessResponse> searchForAdmin(ApprovalStatus status, String keyword, String thisMonth);
}
