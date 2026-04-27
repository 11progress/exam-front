package com.example.examplatform.dto;

import com.example.examplatform.entity.User;
import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String realName;
    private String studentNo;   // 学生才填
    private User.Role role;     // STUDENT / TEACHER / ADMIN
}