package com.my131.refresh_token.service;

import com.my131.refresh_token.entity.User;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.security.Keys;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
@Getter
public class TokenService {
    private final SecretKey secretKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;

    public TokenService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-expiration}") long accessTokenExpiration,
            @Value("${jwt.refresh-token-expiration}") long refreshTokenExpiration
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    /** Access Token 생성
     * 커스텀 claim: userId, role
     * signWith(secretKey)로 서명
     */
    public String generateAccessToken(User user) {
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(user.getUsername())
                .claim("userId", user.getId())
                .claim("role", user.getRole())
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusSeconds(accessTokenExpiration)))
                .signWith(secretKey)
                .compact();
    }

    /** Refresh Token 생성
     * 단순히 UUID 문자열로 생성
     */
    public String generateRefreshToken() {
        return UUID.randomUUID().toString();
    }

    /** Access Token 검증
     * JWT의 서명을 secretKey로 검증
     * 유효하면 payload(Claims)를 꺼내 반환
     * 검증에 실패하거나 만료된 경우 예외 발생
     */
    public Claims validateAccessToken(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                // 서명이 맞는지 검증한 뒤 JWS 객체(헤더 + Claims + 서명) 를 반환
                .parseSignedClaims(token)
                // JWS 객체의 Claims(페이로드) 가져옴
                .getPayload();
    }

    /** Access Token 으로부터 sub(username) 추출 생성
     */
    public String getUsernameFromToken(String token) {
        // 리턴받은 claims 에서 getSubject
        return validateAccessToken(token).getSubject();
    }
}