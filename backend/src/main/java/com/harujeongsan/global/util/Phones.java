package com.harujeongsan.global.util;

import com.harujeongsan.global.exception.BusinessException;

/** 휴대폰 번호는 숫자만 저장한다 — "010-1234-5678" 과 "01012345678" 이 다른 사람이 되지 않게 */
public final class Phones {

    private Phones() {
    }

    public static String normalize(String phone) {
        String digits = phone == null ? "" : phone.replaceAll("\\D", "");
        if (!digits.matches("01[0-9]{8,9}")) {
            throw new BusinessException("휴대폰 번호를 확인하세요");
        }
        return digits;
    }
}
