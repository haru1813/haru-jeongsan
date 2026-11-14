package com.harujeongsan.admin.controller;

import com.harujeongsan.admin.dto.AdminMeResponse;
import com.harujeongsan.admin.dto.LoginRequest;
import com.harujeongsan.admin.dto.LoginResponse;
import com.harujeongsan.admin.service.AdminAuthService;
import com.harujeongsan.auth.controller.RefreshTokenCookie;
import com.harujeongsan.global.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AdminAuthController {

    private final AdminAuthService adminAuthService;
    private final RefreshTokenCookie refreshTokenCookie;

    /** 누구나 호출 가능 (SecurityConfig 에서 permitAll). access token 은 body, refresh token 은 쿠키로 */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        AdminAuthService.LoginResult result = adminAuthService.login(request.loginId(), request.password());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.create(result.tokens().refreshToken()))
                .body(new LoginResponse(result.tokens().accessToken(), result.admin().loginId(), result.admin().name()));
    }

    /** 토큰이 있어야 호출 가능 — 필터가 토큰에서 꺼내 둔 LoginUser 를 받는다 */
    @GetMapping("/me")
    public AdminMeResponse me(@AuthenticationPrincipal LoginUser user) {
        return adminAuthService.me(user.id());
    }
}
