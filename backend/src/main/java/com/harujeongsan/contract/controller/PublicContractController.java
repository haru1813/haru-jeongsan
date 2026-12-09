package com.harujeongsan.contract.controller;

import com.harujeongsan.contract.dto.ContractResponse;
import com.harujeongsan.contract.dto.ContractSignRequest;
import com.harujeongsan.contract.service.ContractLinkService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 로그인 없이 부르는 계약서 API — SecurityConfig 에서 GET 과 이 서명 주소(POST)만 열어뒀다.
 *
 * ※ IP 는 request.getRemoteAddr(). nginx 뒤라 그냥 두면 nginx IP 가 찍힌다 →
 *   application.properties 의 server.forward-headers-strategy=native 가 X-Forwarded-For 의 진짜 IP 로 바꿔 준다.
 */
@RestController
@RequestMapping("/api/public/contracts")
@RequiredArgsConstructor
public class PublicContractController {

    private final ContractLinkService contractLinkService;

    @GetMapping("/{token}")
    public ResponseEntity<ContractResponse> open(@PathVariable String token) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(contractLinkService.open(token));
    }

    @PostMapping("/{token}/sign")
    public ResponseEntity<Void> sign(@PathVariable String token, @Valid @RequestBody ContractSignRequest request,
                                     HttpServletRequest http) {
        contractLinkService.sign(token, request, http.getRemoteAddr(), http.getHeader(HttpHeaders.USER_AGENT));
        return ResponseEntity.noContent().build();
    }
}
