package com.harujeongsan.contract.controller;

import com.harujeongsan.business.domain.Business;
import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.contract.dto.ContractRequest;
import com.harujeongsan.contract.dto.ContractResponse;
import com.harujeongsan.contract.service.ContractService;
import com.harujeongsan.global.security.LoginUser;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 근로계약서는 직원에 딸린 것이라 주소도 직원 아래에 둔다 */
@RestController
@RequestMapping("/api/owner/employees/{employeeId}/contract")
@RequiredArgsConstructor
public class OwnerContractController {

    private final BusinessService businessService;
    private final ContractService contractService;

    /** 최근 계약서 — 아직 없으면 204 */
    @GetMapping
    public ResponseEntity<ContractResponse> latest(@AuthenticationPrincipal LoginUser user, @PathVariable Long employeeId) {
        Long businessId = businessService.approvedOf(user.id()).getId();
        return contractService.latestOf(businessId, employeeId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /** 계약서 보내기 — 내용을 얼리고 직원 휴대폰으로 서명 링크 (서명 전이면 고쳐서 다시 보내기) */
    @PostMapping
    public ResponseEntity<Void> send(@AuthenticationPrincipal LoginUser user, @PathVariable Long employeeId,
                                     @Valid @RequestBody ContractRequest request) {
        Business business = businessService.approvedOf(user.id());
        contractService.send(business, employeeId, request);
        return ResponseEntity.noContent().build();
    }
}
