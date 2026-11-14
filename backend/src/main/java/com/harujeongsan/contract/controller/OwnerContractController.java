package com.harujeongsan.contract.controller;

import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.contract.domain.ContractStatus;
import com.harujeongsan.contract.service.ContractService;
import com.harujeongsan.global.security.LoginUser;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 근로계약서는 직원에 딸린 것이라 주소도 직원 아래에 둔다 */
@RestController
@RequestMapping("/api/owner/employees/{employeeId}/contract")
@RequiredArgsConstructor
public class OwnerContractController {

    private final BusinessService businessService;
    private final ContractService contractService;

    @PostMapping
    public Map<String, ContractStatus> requestSignature(@AuthenticationPrincipal LoginUser user,
                                                        @PathVariable Long employeeId) {
        Long businessId = businessService.approvedOf(user.id()).getId();
        return Map.of("contractStatus", contractService.requestSignature(businessId, employeeId));
    }
}
