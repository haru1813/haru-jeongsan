package com.harujeongsan.verification.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * ★개발용★ 문자 대신 서버 로그에 찍는다 — docker compose logs backend 로 인증번호를 확인한다.
 * 운영에서는 인증번호가 로그에 남으면 안 되므로, 실제 문자 업체 구현으로 바꾸기 전엔 배포하지 않는다.
 */
@Slf4j
@Component
@Profile("!demo")
public class LogSmsSender implements SmsSender {

    @Override
    public void send(String phone, String message) {
        log.warn("[문자 흉내 - 개발용] {} → {}", phone, message);
    }
}
