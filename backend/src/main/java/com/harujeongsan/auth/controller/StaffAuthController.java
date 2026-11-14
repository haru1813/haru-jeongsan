package com.harujeongsan.auth.controller;

import com.harujeongsan.auth.dto.AccessTokenResponse;
import com.harujeongsan.auth.dto.StaffCodeRequest;
import com.harujeongsan.auth.dto.StaffVerifyRequest;
import com.harujeongsan.auth.service.IssuedTokens;
import com.harujeongsan.auth.service.StaffAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth/staff")
@RequiredArgsConstructor
public class StaffAuthController {

    private final StaffAuthService staffAuthService;
    private final RefreshTokenCookie refreshTokenCookie;

    @PostMapping("/code")
    public ResponseEntity<Void> sendCode(@Valid @RequestBody StaffCodeRequest request) {
        staffAuthService.sendCode(request.phone());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify")
    public ResponseEntity<AccessTokenResponse> verify(@Valid @RequestBody StaffVerifyRequest request) {
        IssuedTokens tokens = staffAuthService.verify(request.phone(), request.code());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.create(tokens.refreshToken()))
                .body(new AccessTokenResponse(tokens.accessToken(), tokens.user().role()));
    }
}
