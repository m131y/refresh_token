package com.my131.refresh_token.dto;

import lombok.Getter;
import lombok.Setter;

/**
/* 로그인 요청 DTO
/* 클라이언트 → 서버로 전달되는 로그인 요청 데이터
/* username + password 조합으로 로그인 가능
*/
@Getter
@Setter
public class LoginRequest {
    private String username;
    private String password;
}
