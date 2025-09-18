package com.my131.refresh_token.config;

import com.my131.refresh_token.service.TokenService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final TokenService tokenService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    // spring security 에 인코더 Bean 등록 (BCrypt)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                // CSRF 비활성화 (JWT는 세션 기반이 아니므로 불필요)
                .csrf(AbstractHttpConfigurer::disable)
                // 세션 관리 정책: STATELESS (세션 사용 안 함, 항상 JWT로 인증)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 경로별 인가 규칙
                .authorizeHttpRequests(auth ->
                        auth.requestMatchers("/auth/**", "/h2-console/**").permitAll() // 로그인/회원가입, H2 콘솔은 모두 허용
                                .anyRequest().authenticated() // 그 외 모든 요청은 인증 필요
                )
                // UsernamePasswordAuthenticationFilter (폼 로그인 등 기본 인증 필터) 전에 커스텀 인증 필터 추가
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                // 인증 실패 시 처리 (401 Unauthorized 응답 리턴)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((
                                request,
                                response,
                                authException
                        ) -> {
                            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                            response.getWriter().write("Unauthorized");
                        }))
                // 보통 H2 콘솔 접근을 위해 헤더 보안 설정 끔 (frameOptions 등)
                .headers(AbstractHttpConfigurer::disable)
                // 최종 SecurityFilterChain 객체 빌드
                .build();
    }
}