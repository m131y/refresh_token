package com.my131.refresh_token.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;    // 기본 키

    @Column(unique = true)
    private String username;    // 사용자 이름 (로그인 ID)

    private String password;     // 암호화된 비밀번호
    private String role;     // 사용자 권한 (예: "ROLE_USER", "ROLE_ADMIN")
}