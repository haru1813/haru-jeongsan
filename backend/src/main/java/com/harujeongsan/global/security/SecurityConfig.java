package com.harujeongsan.global.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.harujeongsan.global.exception.ErrorResponse;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtProvider jwtProvider;
    private final ObjectMapper objectMapper;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // access token 은 헤더로 보낸다 → 브라우저가 자동으로 붙이지 않으니 CSRF 대상이 아니다.
                // refresh 쿠키는 SameSite=Strict + /api/auth 경로 한정이라 다른 사이트에서 못 보낸다.
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)   // 스프링 기본 로그인 화면 끄기
                .httpBasic(AbstractHttpConfigurer::disable)

                // ★인가 규칙★ — 위에서부터 처음 맞는 규칙 하나만 적용된다. 그래서 좁은 규칙을 위에 쓴다
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()                              // 로그인·refresh·로그아웃
                        .requestMatchers(HttpMethod.POST, "/api/admin/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/public/**").permitAll()            // 문자 링크(명세서·계약서) — 토큰이 열쇠
                        .requestMatchers(HttpMethod.POST, "/api/public/contracts/*/sign").permitAll() // 링크로 서명 — 쓰기는 이 주소 하나만
                        .requestMatchers("/api/admin/**").hasRole(Role.ADMIN.name())
                        .requestMatchers("/api/owner/**").hasRole(Role.OWNER.name())
                        .requestMatchers("/api/staff/**").hasRole(Role.STAFF.name())
                        .requestMatchers("/error").permitAll()
                        .anyRequest().denyAll())                                                  // 목록에 없는 주소는 전부 거절

                // 실패 응답도 우리 모양 { message } 으로
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, res, ex) -> write(res, 401, "로그인이 필요합니다"))
                        .accessDeniedHandler((req, res, ex) -> write(res, 403, "권한이 없습니다")))

                // 스프링 기본 로그인 필터보다 앞에서 토큰을 검사한다
                .addFilterBefore(new JwtAuthenticationFilter(jwtProvider), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    private void write(HttpServletResponse res, int status, String message) throws IOException {
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        objectMapper.writeValue(res.getWriter(), new ErrorResponse(message));
    }
}
