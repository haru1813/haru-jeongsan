package com.harujeongsan.payroll.service;

import com.harujeongsan.business.domain.Business;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.verification.service.SmsSender;
import java.time.YearMonth;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 명세서 링크를 직원 휴대폰으로 보낸다 — 지금은 SmsSender(로그 흉내), 나중엔 알림톡 템플릿으로 바꾼다.
 *
 * ※ 링크 주소(public-base-url)는 설정으로 뺐다. 로컬 http://localhost:5500 / 배포 https://도메인
 */
@Component
public class PayslipNotifier {

    private final SmsSender smsSender;
    private final String publicBaseUrl;

    public PayslipNotifier(SmsSender smsSender, @Value("${app.public-base-url}") String publicBaseUrl) {
        this.smsSender = smsSender;
        this.publicBaseUrl = publicBaseUrl.replaceAll("/+$", "");
    }

    /** rawToken = 해시 전 원문. 이 문자 말고는 어디에도 원문이 남지 않는다 */
    public void send(Business business, Employee employee, YearMonth month, String rawToken) {
        String message = "[하루정산] %s %d년 %d월 임금명세서가 도착했어요.\n%s/p/%s\n(30일 동안 열 수 있어요)".formatted(
                business.getName(), month.getYear(), month.getMonthValue(), publicBaseUrl, rawToken);
        smsSender.send(employee.getPhone(), message);
    }
}
