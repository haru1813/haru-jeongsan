package com.harujeongsan.admin.controller;

import com.harujeongsan.admin.dto.AdminMeResponse;
import com.harujeongsan.admin.dto.LoginRequest;
import com.harujeongsan.admin.dto.LoginResponse;
import com.harujeongsan.admin.service.AdminAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

    /** 누구나 호출 가능 (SecurityConfig 에서 permitAll) */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return adminAuthService.login(request.loginId(), request.password());
    }

    /** 토큰이 있어야 호출 가능 — 필터가 토큰에서 꺼내 둔 loginId 를 받는다 */
    @GetMapping("/me")
    public AdminMeResponse me(@AuthenticationPrincipal String loginId) {
        return adminAuthService.me(loginId);
    }
}
