package com.harujeongsan.admin.service;

import com.harujeongsan.admin.domain.AdminUser;
import com.harujeongsan.admin.repository.AdminUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 서버가 뜰 때 한 번 실행된다 (ApplicationRunner).
 * 운영자가 한 명도 없고 .env 에 아이디·비밀번호가 있으면 첫 운영자를 만든다.
 * 코드나 SQL 에 비밀번호를 적지 않으려고 이렇게 한다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class InitialAdminCreator implements ApplicationRunner {

    private final AdminUserRepository adminUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.initial.login-id}")
    private String loginId;

    @Value("${admin.initial.password}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        if (adminUserRepository.count() > 0) {
            return;
        }
        if (loginId.isBlank() || password.isBlank()) {
            log.warn("운영자 계정이 없습니다. .env 에 ADMIN_LOGIN_ID, ADMIN_INITIAL_PASSWORD 를 넣고 다시 시작하세요");
            return;
        }
        adminUserRepository.save(new AdminUser(loginId, passwordEncoder.encode(password), "운영자"));
        log.info("첫 운영자 계정을 만들었습니다: {}", loginId);
    }
}
