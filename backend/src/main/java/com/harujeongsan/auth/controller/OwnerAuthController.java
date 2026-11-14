package com.harujeongsan.auth.controller;

import com.harujeongsan.auth.dto.OwnerLoginRequest;
import com.harujeongsan.auth.dto.OwnerLoginResponse;
import com.harujeongsan.auth.dto.OwnerSignupRequest;
import com.harujeongsan.auth.service.OwnerAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 사장님 가입·로그인 — access token 은 body, refresh token 은 httpOnly 쿠키 */
@RestController
@RequestMapping("/api/auth/owner")
@RequiredArgsConstructor
public class OwnerAuthController {

    private final OwnerAuthService ownerAuthService;
    private final RefreshTokenCookie refreshTokenCookie;

    @PostMapping("/signup")
    public ResponseEntity<OwnerLoginResponse> signup(@Valid @RequestBody OwnerSignupRequest request) {
        return respond(HttpStatus.CREATED, ownerAuthService.signup(request));
    }

    @PostMapping("/login")
    public ResponseEntity<OwnerLoginResponse> login(@Valid @RequestBody OwnerLoginRequest request) {
        return respond(HttpStatus.OK, ownerAuthService.login(request.loginId(), request.password()));
    }

    private ResponseEntity<OwnerLoginResponse> respond(HttpStatus status, OwnerAuthService.OwnerLoginResult result) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie.create(result.tokens().refreshToken()))
                .body(new OwnerLoginResponse(result.tokens().accessToken(), result.needsOnboarding()));
    }
}
