package com.harujeongsan.admin.service;

import com.harujeongsan.admin.domain.AdminUser;
import com.harujeongsan.admin.dto.AdminMeResponse;
import com.harujeongsan.admin.repository.AdminUserRepository;
import com.harujeongsan.auth.service.IssuedTokens;
import com.harujeongsan.auth.service.TokenService;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.LoginUser;
import com.harujeongsan.global.security.PasswordLogin;
import com.harujeongsan.global.security.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private final AdminUserRepository adminUserRepository;
    private final PasswordLogin passwordLogin;
    private final TokenService tokenService;

    public record LoginResult(IssuedTokens tokens, AdminMeResponse admin) {
    }

    /**
     * ★noRollbackFor★ — 예외를 던지면 트랜잭션이 기본으로 롤백된다.
     * 그러면 "실패 횟수 +1" 도 같이 취소돼서 5회 잠금이 영원히 안 걸린다. 업무 예외에서는 커밋하게 한다.
     */
    @Transactional(noRollbackFor = BusinessException.class)
    public LoginResult login(String loginId, String password) {
        AdminUser admin = adminUserRepository.findByLoginId(loginId).orElseThrow(PasswordLogin::notFound);
        passwordLogin.check(admin.getLoginAttempts(), admin.getPasswordHash(), password);

        IssuedTokens tokens = tokenService.issue(new LoginUser(admin.getId(), Role.ADMIN));
        return new LoginResult(tokens, AdminMeResponse.from(admin));
    }

    @Transactional(readOnly = true)
    public AdminMeResponse me(Long adminId) {
        return adminUserRepository.findById(adminId)
                .map(AdminMeResponse::from)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "다시 로그인하세요"));
    }
}
