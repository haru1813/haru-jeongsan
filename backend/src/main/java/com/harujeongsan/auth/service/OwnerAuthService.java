package com.harujeongsan.auth.service;

import com.harujeongsan.auth.dto.OwnerSignupRequest;
import com.harujeongsan.business.service.BusinessService;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.LoginUser;
import com.harujeongsan.global.security.Role;
import com.harujeongsan.owner.domain.Owner;
import com.harujeongsan.owner.service.OwnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class OwnerAuthService {

    private final OwnerService ownerService;
    private final BusinessService businessService;
    private final TokenService tokenService;

    /** needsOnboarding = 사업장 등록 전 → 화면이 등록 화면으로 보낸다 */
    public record OwnerLoginResult(IssuedTokens tokens, boolean needsOnboarding) {
    }

    /** 가입하면 바로 로그인 상태 — 다음 화면은 사업장 등록 */
    @Transactional
    public OwnerLoginResult signup(OwnerSignupRequest request) {
        Owner owner = ownerService.join(request.loginId(), request.password(), request.name(), request.phone());
        return new OwnerLoginResult(tokenService.issue(new LoginUser(owner.getId(), Role.OWNER)), true);
    }

    @Transactional(noRollbackFor = BusinessException.class)
    public OwnerLoginResult login(String loginId, String password) {
        Owner owner = ownerService.login(loginId, password);
        IssuedTokens tokens = tokenService.issue(new LoginUser(owner.getId(), Role.OWNER));
        return new OwnerLoginResult(tokens, !businessService.exists(owner.getId()));
    }
}
