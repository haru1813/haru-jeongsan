package com.harujeongsan.contract.dto;

import com.harujeongsan.contract.domain.ContractStatus;
import com.harujeongsan.contract.domain.ContractTerms;
import java.time.LocalDateTime;

/**
 * 계약서 한 장 — 사장님 화면 · 직원 화면 · 문자 링크 화면이 같은 모양을 쓴다.
 * 서명 IP·브라우저는 분쟁 때 꺼내는 증빙이라 화면에는 내보내지 않는다.
 *
 * terms 가 null = V8 이전에 만든 내용 없는 계약서 (다시 보내야 한다)
 */
public record ContractResponse(
        ContractStatus status,
        ContractTerms terms,
        String termsHash,
        LocalDateTime sentAt,
        LocalDateTime viewedAt,
        LocalDateTime signedAt,
        String signedName
) {
}
