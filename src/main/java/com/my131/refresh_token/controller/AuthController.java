package com.my131.refresh_token.controller;

import com.my131.refresh_token.dto.LoginRequest;
import com.my131.refresh_token.dto.RefreshRequest;
import com.my131.refresh_token.dto.TokenResponse;
import com.my131.refresh_token.entity.RefreshToken;
import com.my131.refresh_token.entity.User;
import com.my131.refresh_token.repository.UserRepository;
import com.my131.refresh_token.service.RefreshTokenService;
import com.my131.refresh_token.service.TokenService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;

    /**
     * 로그인 엔드포인트
     * 1. username으로 사용자 조회
     * 2. 비밀번호 검증
     * 3. Access Token + Refresh Token 발급
     */
    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());

        // username 조회 결과가 없거나 비밀번호가 불일치 → 400 Bad Request
        if(optionalUser.isEmpty() || !passwordEncoder.matches(request.getPassword(), optionalUser.get().getPassword())) {
            return ResponseEntity.badRequest().build();
        }

        // Optional<User> 안에 들어있는 실제 User 객체를 꺼내서 user에 저장
        User user = optionalUser.get();

        // Access Token 발급
        String accessToken = tokenService.generateAccessToken(user);

        // Refresh Token 생성 및 저장
        RefreshToken refreshTokenEntity = refreshTokenService.createRefreshToken(user);

        // 클라이언트에 반환할 응답 객체
        TokenResponse response = new TokenResponse(
                accessToken,
                refreshTokenEntity.getToken(),
                tokenService.getAccessTokenExpiration()
        );

        return ResponseEntity.ok(response);
    }

    /**
     * 로그아웃 엔드포인트
     * 1. 전달받은 Refresh Token이 유효한지 확인
     * 2. 해당 사용자의 모든 Refresh Token 폐기
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestBody RefreshRequest request) {
        try {
            // Refresh Token 검증
            RefreshToken refreshToken = refreshTokenService
                    .validateRefreshToken(request.getRefreshToken());

            // 사용자 ID 기반으로 모든 토큰 무효화 (로그아웃 처리)
            refreshTokenService.revokeAllUserTokens(refreshToken.getUserId());

            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            // 유효하지 않은 토큰 → 401 Unauthorized
            return ResponseEntity.status(401).build();
        }
    }

    /**
     * 토큰 갱신 엔드포인트
     * 1. 전달받은 Refresh Token이 유효한지 확인
     * 2. 해당 사용자의 모든 Refresh Token 폐기
     */
    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(@RequestBody RefreshRequest request) {
        try {
            // Refresh Token 검증
            RefreshToken refreshToken = refreshTokenService
                    .validateRefreshToken(request.getRefreshToken());

            // Refresh Token이 참조하는 사용자 조회
            Optional<User> optionalUser = userRepository.findById(refreshToken.getUserId());

            // 사용자가 없으면 → 400 Bad Request
            if(optionalUser.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            User user = optionalUser.get();

            // 새로운 Access Token 발급
            String newAccessToken = tokenService.generateAccessToken(user);

            // Refresh Token 교체 (Rotate 방식: 기존 것 폐기 + 새로운 것 발급)
            RefreshToken newRefreshToken = refreshTokenService.rotateRefreshToken(refreshToken, user);

            // 클라이언트에 반환할 응답 객체
            TokenResponse response = new TokenResponse(
                    newAccessToken,
                    newRefreshToken.getToken(),
                    tokenService.getAccessTokenExpiration()
            );

            return ResponseEntity.ok(response);
        } catch(RuntimeException e) {
            // Refresh Token이 잘못되었을 경우 → 401 Unauthorized
            return ResponseEntity.status(401).build();
        }
    }
}