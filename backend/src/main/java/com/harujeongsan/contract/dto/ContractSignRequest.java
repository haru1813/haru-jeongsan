package com.harujeongsan.contract.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 직원 서명 = 본인 이름 직접 입력 + 동의 체크 (전자문서법상 전자서명으로 쓰는 가장 단순한 방식).
 * agreed 를 boolean(기본값 false)으로 둔 이유: Boolean 이면 값을 빼고 보냈을 때 null 이 @AssertTrue 를 통과한다.
 */
public record ContractSignRequest(
        @NotBlank(message = "이름을 입력하세요") @Size(max = 50, message = "이름이 너무 길어요") String signedName,
        @AssertTrue(message = "계약 내용에 동의해야 서명할 수 있어요") boolean agreed
) {
}
