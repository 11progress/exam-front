package com.example.examplatform.dto;

import lombok.Data;

@Data
@lombok.AllArgsConstructor
public class LoginResponse {
    private Long id;
    private String token;
    private String role;
    private String realName;
}