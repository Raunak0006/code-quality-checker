package com.codequality.checker.service;

import com.codequality.checker.dto.AuthResponse;
import com.codequality.checker.dto.LoginRequest;

public interface AuthService {
    AuthResponse register(String username, String password, String email);
    AuthResponse login(LoginRequest request);
}
