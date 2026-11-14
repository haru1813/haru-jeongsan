package com.harujeongsan.global.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 모든 요청마다 한 번: "Authorization: Bearer 토큰" 이 있으면 검사해서 로그인 상태로 만든다.
 * 토큰이 없거나 틀려도 여기서 막지 않는다 — 그냥 "로그인 안 한 요청" 으로 넘기고,
 * 막을지 말지는 SecurityConfig 의 규칙이 정한다.
 *
 * ※ @Component 를 붙이지 않는다 — 붙이면 스프링이 일반 필터로 한 번 더 등록해서 두 번 실행된다.
 */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String PREFIX = "Bearer ";

    private final JwtProvider jwtProvider;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith(PREFIX)) {
            try {
                Claims claims = jwtProvider.parse(header.substring(PREFIX.length()));
                String role = claims.get("role", String.class);
                var authentication = new UsernamePasswordAuthenticationToken(
                        claims.getSubject(),                                   // principal = loginId
                        null,                                                  // 비밀번호는 이제 필요 없다
                        List.of(new SimpleGrantedAuthority("ROLE_" + role)));  // hasRole("ADMIN") 이 보는 값
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (JwtException | IllegalArgumentException e) {
                // 만료·위조 토큰 → 로그인 안 한 상태 그대로 둔다 (결국 401)
            }
        }
        chain.doFilter(request, response);
    }
}
