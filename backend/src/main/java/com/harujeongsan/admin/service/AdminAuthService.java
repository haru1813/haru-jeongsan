package com.harujeongsan.admin.service;

import com.harujeongsan.admin.domain.AdminUser;
import com.harujeongsan.admin.dto.AdminMeResponse;
import com.harujeongsan.admin.dto.LoginResponse;
import com.harujeongsan.admin.repository.AdminUserRepository;
import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.JwtProvider;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminAuthService {

    private static final String LOGIN_FAILED = "아이디 또는 비밀번호가 맞지 않습니다";

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;

    /**
     * ★noRollbackFor★ — 예외를 던지면 트랜잭션이 기본으로 롤백된다.
     * 그러면 "실패 횟수 +1" 도 같이 취소돼서 5회 잠금이 영원히 안 걸린다. 업무 예외에서는 커밋하게 한다.
     */
    @Transactional(noRollbackFor = BusinessException.class)
    public LoginResponse login(String loginId, String password) {
        LocalDateTime now = LocalDateTime.now();

        // 없는 아이디도 같은 문구 — 어떤 아이디가 있는지 알아내지 못하게
        AdminUser admin = adminUserRepository.findByLoginId(loginId)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, LOGIN_FAILED));

        if (admin.isLocked(now)) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "로그인을 여러 번 실패해 잠겼습니다. 30분 뒤 다시 시도하세요");
        }

        // BCrypt 는 같은 비밀번호도 매번 다른 해시가 나온다 → == 비교가 아니라 matches() 로만 비교
        if (!passwordEncoder.matches(password, admin.getPasswordHash())) {
            admin.loginFailed(now);
            throw new BusinessException(HttpStatus.UNAUTHORIZED, LOGIN_FAILED);
        }

        admin.loginSucceeded(now);
        return new LoginResponse(jwtProvider.createAdminToken(admin.getLoginId()), admin.getLoginId(), admin.getName());
    }

    @Transactional(readOnly = true)
    public AdminMeResponse me(String loginId) {
        return adminUserRepository.findByLoginId(loginId)
                .map(AdminMeResponse::from)
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "다시 로그인하세요"));
    }
}
