package com.harujeongsan.minwage.controller;

import com.harujeongsan.minwage.dto.MinWageResponse;
import com.harujeongsan.minwage.dto.MinWageSaveRequest;
import com.harujeongsan.minwage.service.MinWageService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

// TODO 운영자 로그인이 스프링에 붙으면 /api/admin/** 전체를 인터셉터로 막는다 — 지금은 누구나 호출 가능
@RestController
@RequestMapping("/api/admin/min-wages")
@RequiredArgsConstructor
public class MinWageController {

    private final MinWageService minWageService;

    /** GET /api/admin/min-wages            → 전체
     *  GET /api/admin/min-wages?fromYear=2026 → 2026년 이후만 */
    @GetMapping
    public List<MinWageResponse> list(@RequestParam(required = false) Integer fromYear) {
        return minWageService.list(fromYear);
    }

    /** PUT = "이 연도 값을 이걸로 해라" — 몇 번 보내도 결과가 같다 */
    @PutMapping("/{year}")
    public MinWageResponse save(@PathVariable int year, @Valid @RequestBody MinWageSaveRequest request) {
        return minWageService.save(year, request.hourlyWage());
    }
}
