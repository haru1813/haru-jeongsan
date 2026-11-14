package com.harujeongsan.business.domain;

/** 가입 승인 상태 — 초기에는 운영자가 사장님과 통화해 보고 직접 승인한다 */
public enum ApprovalStatus {
    PENDING,
    APPROVED,
    REJECTED
}
