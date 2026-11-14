package com.harujeongsan.dashboard.controller;

import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.dashboard.dto.DashboardResponse;
import com.harujeongsan.dashboard.service.DashboardService;
import com.harujeongsan.global.security.LoginUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/owner/dashboard")
@RequiredArgsConstructor
public class OwnerDashboardController {

    private final BusinessService businessService;
    private final DashboardService dashboardService;

    @GetMapping
    public DashboardResponse get(@AuthenticationPrincipal LoginUser user) {
        return dashboardService.get(businessService.approvedOf(user.id()));
    }
}
