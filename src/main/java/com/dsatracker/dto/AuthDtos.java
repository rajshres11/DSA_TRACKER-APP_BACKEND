package com.dsatracker.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class AuthDtos {
    public record RegisterRequest(@NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Size(min = 6, max = 100) String password) {
    }

    public record EmailVerificationResponse(String email, boolean verificationRequired, String message) {
    }

    public record EmailOtpRequest(@NotBlank @Email @Size(max = 255) String email) {
    }

    public record EmailOtpVerifyRequest(@NotBlank @Email @Size(max = 255) String email,
            @NotBlank @Pattern(regexp = "[0-9]{6}") String code) {
    }

    public record LoginRequest(String email, String password) {
    }

    public record AuthResponse(String token, String name, String email, String role) {
    }
}
