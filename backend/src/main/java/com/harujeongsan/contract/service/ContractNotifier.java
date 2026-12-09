package com.harujeongsan.contract.service;

import com.harujeongsan.business.domain.Business;
import com.harujeongsan.employee.domain.Employee;
import com.harujeongsan.verification.service.SmsSender;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/** 근로계약서 서명 링크 문자 — PayslipNotifier 와 같은 방식 (지금은 SmsSender = 로그 흉내) */
@Component
public class ContractNotifier {

    private final SmsSender smsSender;
    private final String publicBaseUrl;

    public ContractNotifier(SmsSender smsSender, @Value("${app.public-base-url}") String publicBaseUrl) {
        this.smsSender = smsSender;
        this.publicBaseUrl = publicBaseUrl.replaceAll("/+$", "");
    }

    /** rawToken = 해시 전 원문. 서명 뒤에도 같은 링크가 계약서 사본이 된다 */
    public void send(Business business, Employee employee, String rawToken) {
        String message = "[하루정산] %s에서 근로계약서를 보냈어요. 내용을 확인하고 서명해 주세요.\n%s/c/%s\n(30일 동안 열 수 있어요)"
                .formatted(business.getName(), publicBaseUrl, rawToken);
        smsSender.send(employee.getPhone(), message);
    }
}
