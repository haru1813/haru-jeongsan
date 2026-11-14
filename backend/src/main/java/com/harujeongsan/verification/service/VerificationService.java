package com.harujeongsan.verification.service;

import com.harujeongsan.global.exception.BusinessException;
import com.harujeongsan.global.security.SecureTokens;
import com.harujeongsan.verification.domain.PhoneVerification;
import com.harujeongsan.verification.repository.PhoneVerificationRepository;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 휴대폰 인증번호 발송·확인 — 직원 로그인이 쓴다 */
@Service
@RequiredArgsConstructor
public class VerificationService {

    private static final int VALID_MINUTES = 3;
    private static final int MAX_SENDS_PER_HOUR = 5;

    private final PhoneVerificationRepository repository;
    private final SmsSender smsSender;

    /** phone 은 이미 숫자만으로 정리된 값 */
    @Transactional
    public void send(String phone) {
        LocalDateTime now = LocalDateTime.now();
        // 문자는 돈이다 — 한 번호로 무한정 보내게 두면 문자 요금 폭탄 공격이 된다
        if (repository.countByPhoneAndCreatedAtAfter(phone, now.minusHours(1)) >= MAX_SENDS_PER_HOUR) {
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, "인증번호를 너무 많이 요청했어요. 1시간 뒤 다시 시도해 주세요");
        }
        String code = SecureTokens.randomDigits6();
        repository.save(new PhoneVerification(phone, SecureTokens.sha256Hex(code), now, VALID_MINUTES));
        smsSender.send(phone, "[하루정산] 인증번호 " + code + " (3분 안에 입력)");
    }

    /**
     * 맞으면 그 번호를 "사용됨" 으로, 틀리면 실패 횟수 +1.
     * 틀려도 횟수는 저장돼야 하므로 업무 예외에서는 롤백하지 않는다 (운영자 로그인 5회 잠금과 같은 이유)
     */
    @Transactional(noRollbackFor = BusinessException.class)
    public void verify(String phone, String code) {
        LocalDateTime now = LocalDateTime.now();
        PhoneVerification verification = repository.findFirstByPhoneOrderByIdDesc(phone)
                .filter(v -> v.isUsable(now))
                .orElseThrow(() -> new BusinessException(HttpStatus.UNAUTHORIZED, "인증번호를 다시 받아 주세요"));

        // 해시끼리 비교도 걸리는 시간이 일정한 방법으로 (어디까지 맞았는지 시간 차로 새지 않게)
        boolean matches = MessageDigest.isEqual(
                verification.getCodeHash().getBytes(StandardCharsets.UTF_8),
                SecureTokens.sha256Hex(code == null ? "" : code).getBytes(StandardCharsets.UTF_8));
        if (!matches) {
            verification.failed();
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "인증번호가 맞지 않아요");
        }
        verification.use();
    }
}
