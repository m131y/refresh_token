package com.my131.refresh_token.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api")
public class ApiController {
    @GetMapping("/profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> getProfile(Authentication authentication) {
        log.info("controller auth : {}", authentication);
        return ResponseEntity.ok(Map.of(
                "username", authentication.getName(),
                "message", "프로필 정보입니다",
                "timestamp", Instant.now()
        ));
    }
}