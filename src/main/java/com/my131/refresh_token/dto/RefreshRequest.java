package com.my131.refresh_token.dto;

import lombok.*;

import java.time.LocalDateTime;

/**
/* RefreshToken 갱신 요청 DTO
/* 클라이언트 → 서버로 반환되는 데이터
/* JWT RefreshToken, 해당 토큰 사용자 ID, 리프레시 토큰 만료 시각 포함
*/
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RefreshRequest {
    private String refreshToken;
    private Long userId;
    private LocalDateTime expiresAt;
}
