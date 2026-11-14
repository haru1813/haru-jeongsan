package com.harujeongsan.contract.domain;

/**
 * 근로계약서 상태: 작성 전 → 서명 요청 → 서명 완료
 * NONE 은 DB 에 저장되지 않는다 — 계약서 줄이 하나도 없을 때 화면에 보여주는 값
 */
public enum ContractStatus {
    NONE,
    SENT,
    SIGNED
}
