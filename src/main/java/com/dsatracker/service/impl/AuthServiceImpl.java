package com.dsatracker.service.impl;

import com.dsatracker.service.*;
import com.dsatracker.dto.AuthDtos.*;
import com.dsatracker.entity.*;
import com.dsatracker.repository.*;
import com.dsatracker.security.*;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final EmailOtpService emailOtp;

    public AuthServiceImpl(UserRepository u, PasswordEncoder e, JwtService j, EmailOtpService o) {
        users = u;
        encoder = e;
        jwt = j;
        emailOtp = o;
    }

    public EmailVerificationResponse register(RegisterRequest r) {
        if (r == null || r.name() == null || r.name().isBlank() || r.email() == null || r.email().isBlank()
                || r.password() == null || r.password().length() < 6) {
            throw new IllegalArgumentException("Enter your name, a valid email, and a password of at least 6 characters.");
        }
        String email = r.email().trim().toLowerCase(Locale.ROOT);
        User u = users.findByEmail(email).orElse(null);
        if (u != null && u.isEmailVerified()) throw new IllegalArgumentException("Email already registered. Please sign in.");
        if (u == null) {
            u = new User(r.name().trim(), email, encoder.encode(r.password()), Role.USER);
            u.setEmailVerified(false);
        } else {
            // Allow the mailbox owner to restart a pending signup with their chosen credentials.
            u.setName(r.name().trim());
            u.setPassword(encoder.encode(r.password()));
        }
        u = users.save(u);
        emailOtp.issueSignupCode(u);
        return new EmailVerificationResponse(email, true, "Enter the 6-digit code sent to your email. It expires in 10 minutes.");
    }

    @Transactional
    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!encoder.matches(r.password(), u.getPassword()))
            throw new IllegalArgumentException("Invalid email or password");
        if (!u.isEmailVerified()) throw new IllegalArgumentException("Verify your email before signing in.");
        return new AuthResponse(jwt.generate(u.getEmail(), u.getAuthVersion()), u.getName(), u.getEmail(), u.getRole().name());
    }

    public void requestEmailLoginCode(EmailOtpRequest r) {
        emailOtp.requestLoginCode(r == null ? null : r.email());
    }

    public AuthResponse verifyEmailLoginCode(EmailOtpVerifyRequest r) {
        return emailOtp.verifyLogin(r == null ? null : r.email(), r == null ? null : r.code());
    }

    public AuthResponse verifyRegistrationEmail(EmailOtpVerifyRequest r) {
        return emailOtp.verifySignup(r == null ? null : r.email(), r == null ? null : r.code());
    }
}
