package com.harujeongsan.auth.dto;

/** needsOnboarding = true 면 사업장 등록 화면으로 */
public record OwnerLoginResponse(String accessToken, boolean needsOnboarding) {
}
