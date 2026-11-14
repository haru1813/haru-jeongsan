package com.harujeongsan.verification.repository;

import com.harujeongsan.verification.domain.PhoneVerification;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PhoneVerificationRepository extends JpaRepository<PhoneVerification, Long> {

    long countByPhoneAndCreatedAtAfter(String phone, LocalDateTime after);

    /** 가장 최근에 보낸 번호 하나만 유효하다 — 예전 번호는 못 쓴다 */
    Optional<PhoneVerification> findFirstByPhoneOrderByIdDesc(String phone);
}
