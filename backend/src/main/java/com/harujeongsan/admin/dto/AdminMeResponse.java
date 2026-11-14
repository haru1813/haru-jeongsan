package com.harujeongsan.admin.dto;

import com.harujeongsan.admin.domain.AdminUser;

public record AdminMeResponse(String loginId, String name) {

    public static AdminMeResponse from(AdminUser adminUser) {
        return new AdminMeResponse(adminUser.getLoginId(), adminUser.getName());
    }
}
