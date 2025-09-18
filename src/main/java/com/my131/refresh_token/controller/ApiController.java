package com.my131.refresh_token.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiController {
    /**
     * 일반 사용자 프로필 조회 API
     * - GET /api/profile
     * - USER 권한일 때 접근 가능
     *
     */
    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> getProfile(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "username", authentication.getName(), // JWT 토큰에서 사용자 이름 추출
                "message", "프로필 정보입니다",
                "timestamp", Instant.now()
        ));
    }

    /**
     * 관리자 전용 API
     * - GET /api/admin
     * - "ADMIN" 권한일 때 접근 가능
     * - JWT 토큰이 인증 필터를 통과해야 Authentication 객체가 주입됨
     */
    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAdmin(Authentication authentication) {
        return ResponseEntity.ok(Map.of(
                "username", authentication.getName(), // JWT 토큰에서 사용자 이름 추출
                "message", "관리자 정보입니다",
                "timestamp", Instant.now()
        ));
    }
}