package com.corebank.service;

import com.corebank.dto.AuthResponse;
import com.corebank.dto.LoginRequest;
import com.corebank.dto.RefreshTokenRequest;
import com.corebank.dto.RegisterRequest;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(LoginRequest request, String ipAddress);
    AuthResponse refreshToken(RefreshTokenRequest request);
    void logout(String userEmail, String ipAddress);
}
