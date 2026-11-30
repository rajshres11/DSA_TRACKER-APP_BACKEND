package com.dsatracker.service;

import com.dsatracker.dto.AuthDtos.*;

public interface AuthService {
    AuthResponse register(RegisterRequest r);

    AuthResponse login(LoginRequest r);
}