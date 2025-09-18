package com.my131.refresh_token.config;

import com.my131.refresh_token.service.TokenService;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * 커스텀 인증 필터
 * OncePerRequestFilter를 상속 → 요청마다 단 한 번만 실행됨.
 * 클라이언트가 보낸 HTTP 요청에서 JWT 액세스 토큰을 꺼내 검증
 * 유효하면 인증 정보를 SecurityContextHolder에 저장해서 인증된 상태로 요청을 진행
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final TokenService tokenService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 클라이언트 요청 헤더에서 JWT 추출.
        // 보통 "Authorization: Bearer <JWT>" 형태로 전달
        String authHeader = request.getHeader("Authorization");

        // "Bearer " 부분 제거 후 순수 토큰만 꺼냄.
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);

            try {
                // 유효성 검사 후 Claims 반환
                Claims claims = tokenService.validateAccessToken(token);
                String username = claims.getSubject();
                String role = claims.get("role", String.class);

                // JWT claims의 role 값으로 스프링 시큐리티 권한 객체(GrantedAuthority) 생성
                // SimpleGrantedAuthority : 스프링 시큐리티에서 제공하는 권한 표현 클래스. 내부적으로 String authority 하나만 가짐
                // 권한을 여러 개 가질수 있으므로 List로 설정
                // ROLE_ + 권한 양식에 맞춰 저장
                List<SimpleGrantedAuthority> authorities = List.of(
                        new SimpleGrantedAuthority("ROLE_" + role)
                );

                // 토큰에서 꺼낸 사용자 정보를 기반으로 Authentication 객체 생성
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        authorities
                );

                // SecurityContext에 인증 객체 저장
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {

            }
        }

        // 다음 필터로 요청 전달
        // 필터 체인은 항상 다음 단계로 이어져야 함
        filterChain.doFilter(request, response);
    }
}
