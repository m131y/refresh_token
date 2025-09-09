package com.my131.refresh_token.controller;

import com.my131.refresh_token.dto.LoginRequest;
import com.my131.refresh_token.dto.TokenResponse;
import com.my131.refresh_token.entity.RefreshToken;
import com.my131.refresh_token.entity.User;
import com.my131.refresh_token.repository.UserRepository;
import com.my131.refresh_token.service.RefreshTokenService;
import com.my131.refresh_token.service.TokenService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.Response;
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

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
        Optional<User> optionalUser = userRepository.findByUsername(request.getUsername());

        if (optionalUser.isEmpty() || !passwordEncoder.matches(request.getPassword(), optionalUser.get().getPassword())) {
            return ResponseEntity.badRequest().build();
        }

        User user = optionalUser.get();

        String accessToken = tokenService.generateAccessToken(user);
        RefreshToken refreshTokenEntity = refreshTokenService.createRefreshToken(user);

        TokenResponse response = new TokenResponse(
                accessToken,
                refreshTokenEntity.getToken(),
                tokenService.getAccessTokenExpiration()
        );

        return ResponseEntity.ok(response);
    }
}
