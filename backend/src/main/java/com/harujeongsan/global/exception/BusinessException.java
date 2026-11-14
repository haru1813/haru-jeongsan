package com.harujeongsan.global.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** 업무 규칙 위반 — 메시지가 그대로 화면에 나간다 */
@Getter
public class BusinessException extends RuntimeException {

    private final HttpStatus status;

    public BusinessException(String message) {
        this(HttpStatus.BAD_REQUEST, message);
    }

    public BusinessException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}
