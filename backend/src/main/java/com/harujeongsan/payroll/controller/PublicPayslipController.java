package com.harujeongsan.payroll.controller;

import com.harujeongsan.payroll.dto.PublicPayslipResponse;
import com.harujeongsan.payroll.service.PayslipLinkService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 로그인 없이 부르는 API — SecurityConfig 에서 GET /api/public/** 만 열어뒀다 */
@RestController
@RequestMapping("/api/public/payslips")
@RequiredArgsConstructor
public class PublicPayslipController {

    private final PayslipLinkService payslipLinkService;

    /** GET /api/public/payslips/{64자 토큰} — 급여 정보라 브라우저·프록시에 캐시하지 않는다 */
    @GetMapping("/{token}")
    public ResponseEntity<PublicPayslipResponse> open(@PathVariable String token) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(payslipLinkService.open(token));
    }
}
