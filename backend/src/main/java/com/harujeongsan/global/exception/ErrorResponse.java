package com.harujeongsan.global.exception;

/** 실패 응답 모양: { "message": "..." } */
public record ErrorResponse(String message) {
}
