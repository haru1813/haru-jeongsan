package com.harujeongsan.demo;

import com.harujeongsan.verification.service.SmsSender;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** 방문자가 넣은 번호와 링크를 로그에도 남기지 않으려고, 시연 사이트에서는 아무것도 안 한다 */
@Component
@Profile("demo")
public class DemoSmsSender implements SmsSender {

    @Override
    public void send(String phone, String message) {
    }
}
