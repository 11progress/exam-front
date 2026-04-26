package com.example.examplatform.dto;

import lombok.Data;

@Data
@lombok.AllArgsConstructor
public class LoginResponse {
    private String token;
    private String role;
    private String realName;
}