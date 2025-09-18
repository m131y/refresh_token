package com.my131.refresh_token.config;

import com.my131.refresh_token.dto.UserDto;
import com.my131.refresh_token.entity.User;
import com.my131.refresh_token.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 개발/테스트 실습용 기본 계정(user, admin) 생성
 * 애플리케이션 실행 시점에 초기 사용자 데이터를 DB에 저장
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("user").isEmpty()) {
            UserDto userDto = UserDto.builder()
                    .username("user")
                    .password(passwordEncoder.encode("password"))
                    .role("USER")
                    .build();

            User user = new User();
            user.setUsername(userDto.getUsername());
            user.setPassword(userDto.getPassword());
            user.setRole(userDto.getRole());
            userRepository.save(user);
        }

        if (userRepository.findByUsername("admin").isEmpty()) {
            UserDto adminDto = UserDto.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("password"))
                    .role("ADMIN")
                    .build();

            User admin = new User();
            admin.setUsername(adminDto.getUsername());
            admin.setPassword(adminDto.getPassword());
            admin.setRole(adminDto.getRole());
            userRepository.save(admin);
        }
    }
}