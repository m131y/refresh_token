package com.my131.refresh_token.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "refresh_tokens")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;    // 기본 키

    private String token;          // 실제 Refresh Token 값
    private Long userId;           // 토큰 사용자 Id 매핑 (User 엔티티 Id)
    private LocalDateTime expiresAt; // 만료 시간 (예: 발급 후 7일)
    private boolean used = false;    // 토큰이 이미 사용(로테이션)되었는지 여부

    /**
     * 토큰이 만료되었는지 체크하는 메서드
     * 현재 시간이 expiresAt 이후라면 true
     */
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }
}