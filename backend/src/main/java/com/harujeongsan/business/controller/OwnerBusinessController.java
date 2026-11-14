package com.harujeongsan.business.controller;

import com.harujeongsan.business.dto.BusinessRegisterRequest;
import com.harujeongsan.business.dto.BusinessResponse;
import com.harujeongsan.business.dto.BusinessUpdateRequest;
import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.global.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 내 사업장 — "내" 는 토큰의 사장님 id 로만 정한다. 주소에 사업장 id 가 없다 */
@RestController
@RequestMapping("/api/owner/business")
@RequiredArgsConstructor
public class OwnerBusinessController {

    private final BusinessService businessService;

    /** 등록 전이면 204(내용 없음) — 화면은 이걸 보고 등록 화면으로 보낸다 */
    @GetMapping
    public ResponseEntity<BusinessResponse> get(@AuthenticationPrincipal LoginUser user) {
        return businessService.findMine(user.id())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping
    public BusinessResponse register(@AuthenticationPrincipal LoginUser user,
                                     @Valid @RequestBody BusinessRegisterRequest request) {
        return businessService.register(user.id(), request);
    }

    @PutMapping
    public BusinessResponse update(@AuthenticationPrincipal LoginUser user,
                                   @Valid @RequestBody BusinessUpdateRequest request) {
        return businessService.update(user.id(), request);
    }
}
