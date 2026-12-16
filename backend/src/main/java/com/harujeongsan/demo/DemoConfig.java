package com.harujeongsan.demo;

import com.harujeongsan.global.exception.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 공개 시연 사이트 설정 — SPRING_PROFILES_ACTIVE=demo 일 때만 켜진다.
 * 이 패키지(demo)를 통째로 지워도 본 서비스는 그대로 돌아간다 (본 서비스 코드는 demo 를 모른다).
 */
@Configuration
@Profile("demo")
@EnableScheduling
@RequiredArgsConstructor
public class DemoConfig implements WebMvcConfigurer {

    private final DemoDataService demoDataService;

    /** 서버가 뜰 때 시연 데이터를 새로 만든다 */
    @Bean
    ApplicationRunner demoDataInitializer() {
        return args -> demoDataService.reset();
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 방문자의 진짜 이름·전화번호를 받지 않으려고 가입과 문자 인증을 닫는다.
        // 화면에서만 숨기면 API 를 직접 부를 수 있으니 서버에서 막는다.
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
                throw new BusinessException(HttpStatus.FORBIDDEN, "시연 사이트에서는 쓸 수 없는 기능이에요");
            }
        }).addPathPatterns("/api/auth/owner/signup", "/api/auth/staff/code", "/api/auth/staff/verify");

        // 비밀번호가 공개된 계정이라 잠금이 지켜 주는 게 없다.
        // 오히려 누가 일부러 5번 틀리면 다른 방문자까지 30분 동안 못 들어온다 → 로그인 전에 푼다.
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
                demoDataService.unlockOwner();
                return true;
            }
        }).addPathPatterns("/api/auth/owner/login");
    }
}
