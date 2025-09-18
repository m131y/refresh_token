package com.my131.refresh_token.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

/**
/* 인증(로그인) 응답 DTO
/* 서버 → 클라이언트로 반환되는 데이터
/* JWT AccessToken, RefreshToken, Access Token 만료 시간 포함
*/
@Getter
@Setter
@AllArgsConstructor
public class TokenResponse {
    private String accessToken;
    private String refreshToken;
    private long expiresIn;
}
