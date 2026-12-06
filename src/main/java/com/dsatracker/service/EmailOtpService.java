package com.dsatracker.service;

import com.dsatracker.dto.AuthDtos.AuthResponse;
import com.dsatracker.entity.User;
import com.dsatracker.exception.AuthApiException;
import com.dsatracker.repository.UserRepository;
import com.dsatracker.security.JwtService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmailOtpService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_FAILED_CODES = 5;
    private static final int RESEND_SECONDS = 60;

    private final UserRepository users;
    private final EmailDeliveryService delivery;
    private final JwtService jwt;

    public EmailOtpService(UserRepository users, EmailDeliveryService delivery, JwtService jwt) {
        this.users = users;
        this.delivery = delivery;
        this.jwt = jwt;
    }

    @Transactional
    public void issueSignupCode(User user) {
        issue(user, "VERIFY_EMAIL");
    }

    @Transactional(noRollbackFor = AuthApiException.class)
    public void requestLoginCode(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new AuthApiException(HttpStatus.BAD_REQUEST, "Enter your email address first.");
        }
        User user = users.findByEmailForUpdate(normalizeEmail(rawEmail))
                .orElseThrow(() -> new AuthApiException(HttpStatus.NOT_FOUND,
                        "No account is registered with this email. Sign up first, then verify your email."));
        if (!user.isEmailVerified()) {
            throw new AuthApiException(HttpStatus.CONFLICT,
                    "This email has not been verified. Finish sign-up and verify the email before signing in.");
        }
        enforceResendLimit(user);
        issue(user, "LOGIN");
    }

    @Transactional(noRollbackFor = AuthApiException.class)
    public AuthResponse verifySignup(String rawEmail, String suppliedCode) {
        User user = verifyCode(rawEmail, suppliedCode, "VERIFY_EMAIL");
        user.setEmailVerified(true);
        clearCode(user);
        users.save(user);
        return new AuthResponse(jwt.generate(user.getEmail(), user.getAuthVersion()), user.getName(),
                user.getEmail(), user.getRole().name());
    }

    @Transactional(noRollbackFor = AuthApiException.class)
    public AuthResponse verifyLogin(String rawEmail, String suppliedCode) {
        User user = verifyCode(rawEmail, suppliedCode, "LOGIN");
        clearCode(user);
        users.save(user);
        return new AuthResponse(jwt.generate(user.getEmail(), user.getAuthVersion()), user.getName(),
                user.getEmail(), user.getRole().name());
    }

    private User verifyCode(String rawEmail, String suppliedCode, String purpose) {
        String email = normalizeEmail(rawEmail);
        User user = users.findByEmailForUpdate(email)
                .orElseThrow(() -> invalidCode());
        if (user.getEmailOtpPurpose() == null || !purpose.equals(user.getEmailOtpPurpose())
                || user.getEmailOtpHash() == null || user.getEmailOtpExpiresAt() == null
                || LocalDateTime.now().isAfter(user.getEmailOtpExpiresAt())) {
            clearCode(user);
            users.save(user);
            throw invalidCode();
        }
        if (user.getEmailOtpFailedAttempts() >= MAX_FAILED_CODES) {
            throw new AuthApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many incorrect codes. Request a new code and try again.");
        }
        String expected = user.getEmailOtpHash();
        String actual = hash(email, suppliedCode == null ? "" : suppliedCode.trim());
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII), actual.getBytes(StandardCharsets.US_ASCII))) {
            user.setEmailOtpFailedAttempts(user.getEmailOtpFailedAttempts() + 1);
            users.saveAndFlush(user);
            if (user.getEmailOtpFailedAttempts() >= MAX_FAILED_CODES) {
                throw new AuthApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many incorrect codes. Request a new code and try again.");
            }
            throw new AuthApiException(HttpStatus.UNAUTHORIZED, "That code is incorrect or expired.");
        }
        return user;
    }

    private void issue(User user, String purpose) {
        enforceResendLimit(user);
        String code = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        user.setEmailOtpHash(hash(normalizeEmail(user.getEmail()), code));
        user.setEmailOtpPurpose(purpose);
        user.setEmailOtpExpiresAt(LocalDateTime.now().plusMinutes(10));
        user.setEmailOtpLastSentAt(LocalDateTime.now());
        user.setEmailOtpFailedAttempts(0);
        users.saveAndFlush(user);
        try {
            delivery.sendCode(user.getEmail(), code, purpose);
        } catch (RuntimeException failure) {
            clearCode(user);
            users.saveAndFlush(user);
            throw new AuthApiException(HttpStatus.SERVICE_UNAVAILABLE,
                    "We couldn't send your email code. Check backend email settings and try again.");
        }
    }

    private void enforceResendLimit(User user) {
        LocalDateTime lastSent = user.getEmailOtpLastSentAt();
        if (lastSent != null && LocalDateTime.now().isBefore(lastSent.plusSeconds(RESEND_SECONDS))) {
            throw new AuthApiException(HttpStatus.TOO_MANY_REQUESTS, "Wait one minute before requesting another email code.");
        }
    }

    private static void clearCode(User user) {
        user.setEmailOtpHash(null);
        user.setEmailOtpPurpose(null);
        user.setEmailOtpExpiresAt(null);
        user.setEmailOtpLastSentAt(null);
        user.setEmailOtpFailedAttempts(0);
    }

    private static String normalizeEmail(String email) {
        if (email == null) throw invalidCode();
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String hash(String email, String code) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest((email + "\0" + code).getBytes(StandardCharsets.UTF_8)));
        } catch (Exception failure) {
            throw new IllegalStateException("Could not hash email verification code", failure);
        }
    }

    private static AuthApiException invalidCode() {
        return new AuthApiException(HttpStatus.UNAUTHORIZED, "That code is incorrect or expired.");
    }
}
