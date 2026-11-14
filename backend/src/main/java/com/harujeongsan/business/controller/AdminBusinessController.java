package com.harujeongsan.business.controller;

import com.harujeongsan.business.domain.ApprovalStatus;
import com.harujeongsan.business.dto.AdminBusinessResponse;
import com.harujeongsan.business.dto.RejectRequest;
import com.harujeongsan.business.service.BusinessService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 운영자 — 가입 승인·고객사 목록 */
@RestController
@RequestMapping("/api/admin/businesses")
@RequiredArgsConstructor
public class AdminBusinessController {

    private final BusinessService businessService;

    /** GET /api/admin/businesses?status=PENDING&keyword=카페 — 둘 다 빼면 전체 */
    @GetMapping
    public List<AdminBusinessResponse> search(@RequestParam(required = false) ApprovalStatus status,
                                              @RequestParam(required = false) String keyword) {
        return businessService.searchForAdmin(status, keyword);
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Void> approve(@PathVariable Long id) {
        businessService.approve(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Void> reject(@PathVariable Long id, @Valid @RequestBody RejectRequest request) {
        businessService.reject(id, request.reason());
        return ResponseEntity.noContent().build();
    }
}
