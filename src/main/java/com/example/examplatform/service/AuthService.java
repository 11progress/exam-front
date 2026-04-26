package com.example.examplatform.service;

import com.example.examplatform.dto.LoginRequest;
import com.example.examplatform.dto.LoginResponse;
import com.example.examplatform.dto.RegisterRequest;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    void register(RegisterRequest request);
}