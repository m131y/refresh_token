package com.my131.refresh_token.service;

import com.my131.refresh_token.dto.RefreshRequest;
import com.my131.refresh_token.entity.RefreshToken;
import com.my131.refresh_token.entity.User;
import com.my131.refresh_token.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenService tokenService;


    /**
     * 새로운 RefreshToken 발급
     * 1. 해당 유저의 기존 RefreshToken 삭제
     * 2. 새로운 UUID 기반 토큰 생성
     * 3. 만료시간 설정
     * 4. DB에 저장 후 반환
     */
    @Transactional
    public RefreshToken createRefreshToken(User user) {
        // 기존 Refresh Token 삭제
        refreshTokenRepository.deleteByUserId(user.getId());

        // 새로운 Refresh Token 생성
        String newRefreshToken = tokenService.generateRefreshToken();
        LocalDateTime expiresAt = LocalDateTime.now()
                .plusSeconds(tokenService.getRefreshTokenExpiration());

        // 새로운 Refresh Token 으로 요청 dto 빌드
        RefreshRequest dto = RefreshRequest.builder()
                .refreshToken(newRefreshToken)
                .userId(user.getId())
                .expiresAt(expiresAt)
                .build();

        // 요청 dto로 새로운 Refresh Token 생성 후 DB에 저장
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setToken(dto.getRefreshToken());
        refreshToken.setUserId(dto.getUserId());
        refreshToken.setExpiresAt(dto.getExpiresAt());
        refreshToken.setUsed(false);

        return refreshTokenRepository.save(refreshToken);
    }

    /** Refresh Token 검증
     * 1. DB에서 해당 토큰 존재 & 아직 사용 안 된 것 조회
     * 2. 없으면 RuntimeException (잘못된 토큰)
     * 3. 만료 여부 확인 후 만료면 예외
     * 4. 유효하면 엔티티 반환
     */
    public RefreshToken validateRefreshToken(String token) {
        Optional<RefreshToken> optionalToken = refreshTokenRepository.findByTokenAndUsedFalse(token);

        if (optionalToken.isEmpty()) {
            throw new RuntimeException("Invalid refresh token");
        }

        RefreshToken refreshToken = optionalToken.get();

        if(refreshToken.isExpired()) {
            throw new RuntimeException("Refresh token expired");
        }

        return refreshToken;
    }
    /**
     * Refresh Token 로테이션 (재발급)
     * - 기존 토큰을 '사용됨(used=true)' 처리
     * - 새로운 토큰을 발급하여 교체
     */
    @Transactional
    public RefreshToken rotateRefreshToken(RefreshToken oldToken, User user)
    {
        oldToken.setUsed(true);
        refreshTokenRepository.save(oldToken);

        return createRefreshToken(user);
    }
    /**
     * 특정 유저의 Refresh Token 폐기
     * (로그아웃 시 호출)
     */
    @Transactional
    public void revokeAllUserTokens(Long userId) {
        refreshTokenRepository.deleteByUserId(userId);
    }
}