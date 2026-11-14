package com.harujeongsan.global.security;

/**
 * 토큰에서 꺼낸 "지금 로그인한 사람". 컨트롤러에서 @AuthenticationPrincipal LoginUser 로 받는다.
 *   id 의 뜻은 role 마다 다르다: ADMIN = admin_user.id, OWNER = owner.id, STAFF = employee.id
 * ★사장님·직원 API 는 이 id 만 믿는다★ — 요청 body·주소로 들어온 "내 ID" 는 절대 쓰지 않는다 (IDOR 방지)
 */
public record LoginUser(Long id, Role role) {
}
