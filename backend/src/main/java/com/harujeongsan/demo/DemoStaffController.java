package com.harujeongsan.demo;

import com.harujeongsan.auth.controller.RefreshTokenCookie;
import com.harujeongsan.auth.dto.AccessTokenResponse;
import com.harujeongsan.auth.service.IssuedTokens;
import com.harujeongsan.auth.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/** 시연 사이트는 문자가 안 나가니, 인증번호 없이 정해진 시연 직원 한 명으로만 들어간다 */
@RestController
@Profile("demo")
@RequiredArgsConstructor
public class DemoStaffController {

    private final DemoDataService demoDataService;
    private final TokenService tokenService;
    private final RefreshTokenCookie refreshTokenCookie;

    @PostMapping("/api/auth/staff/demo")
    public ResponseEntity<AccessTokenResponse> login() {
        IssuedTokens tokens = tokenService.issue(demoDataService.demoStaff());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.create(tokens.refreshToken()))
                .body(new AccessTokenResponse(tokens.accessToken(), tokens.user().role()));
    }
}
