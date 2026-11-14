package com.harujeongsan.auth.repository;

import com.harujeongsan.auth.domain.RefreshToken;
import com.harujeongsan.global.security.Role;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    /** 그 사람의 모든 기기에서 로그아웃 (직원 삭제 등) */
    void deleteByRoleAndSubjectId(Role role, Long subjectId);
}
