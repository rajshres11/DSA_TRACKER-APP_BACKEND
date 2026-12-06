package com.dsatracker.controller;

import com.dsatracker.dto.AuthDtos.*;
import com.dsatracker.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService s) {
        service = s;
    }

    @PostMapping("/register")
    public EmailVerificationResponse register(@Valid @RequestBody RegisterRequest r) {
        return service.register(r);
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest r) {
        return service.login(r);
    }

    @PostMapping("/verify-email")
    public AuthResponse verifyEmail(@Valid @RequestBody EmailOtpVerifyRequest r) {
        return service.verifyRegistrationEmail(r);
    }

    @PostMapping("/email-otp/request")
    public java.util.Map<String, String> requestEmailLoginCode(@Valid @RequestBody EmailOtpRequest r) {
        service.requestEmailLoginCode(r);
        return java.util.Map.of("message", "A sign-in code was sent. Check your inbox and spam folder.");
    }

    @PostMapping("/email-otp/verify")
    public AuthResponse verifyEmailLoginCode(@Valid @RequestBody EmailOtpVerifyRequest r) {
        return service.verifyEmailLoginCode(r);
    }
}
