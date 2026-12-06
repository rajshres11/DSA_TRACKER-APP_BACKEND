package com.dsatracker.service;

import com.dsatracker.dto.AuthDtos.*;

public interface AuthService {
    EmailVerificationResponse register(RegisterRequest r);

    AuthResponse login(LoginRequest r);

    void requestEmailLoginCode(EmailOtpRequest r);

    AuthResponse verifyEmailLoginCode(EmailOtpVerifyRequest r);

    AuthResponse verifyRegistrationEmail(EmailOtpVerifyRequest r);
}
