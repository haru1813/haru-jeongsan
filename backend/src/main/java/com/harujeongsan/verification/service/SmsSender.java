package com.harujeongsan.verification.service;

/**
 * 문자 보내기 — 인터페이스로 둬서 실제 업체(알리고·NHN 등)로 바꿀 때 이 구현만 갈아끼운다.
 * 지금 구현은 LogSmsSender(로그에 찍기) 하나뿐이다.
 */
public interface SmsSender {

    void send(String phone, String message);
}
