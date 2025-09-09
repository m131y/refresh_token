package com.my131.refresh_token.dto;

import lombok.*;

import java.time.LocalDateTime;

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
