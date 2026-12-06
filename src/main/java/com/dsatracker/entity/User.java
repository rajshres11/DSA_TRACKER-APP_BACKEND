package com.dsatracker.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String password;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.USER;
    @Column(nullable = false)
    private long credits = 0;
    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified = true;
    @Column(name = "email_otp_hash", length = 64)
    private String emailOtpHash;
    @Column(name = "email_otp_purpose", length = 20)
    private String emailOtpPurpose;
    @Column(name = "email_otp_expires_at")
    private LocalDateTime emailOtpExpiresAt;
    @Column(name = "email_otp_last_sent_at")
    private LocalDateTime emailOtpLastSentAt;
    @Column(name = "email_otp_failed_attempts", nullable = false)
    private int emailOtpFailedAttempts = 0;
    @Column(name = "auth_version", nullable = false)
    private long authVersion = 0;
    private LocalDateTime createdAt = LocalDateTime.now();

    public User() {
    }

    public User(String name, String email, String password, Role role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }

    public long getCredits() {
        return credits;
    }

    public boolean isEmailVerified() { return emailVerified; }
    public String getEmailOtpHash() { return emailOtpHash; }
    public String getEmailOtpPurpose() { return emailOtpPurpose; }
    public LocalDateTime getEmailOtpExpiresAt() { return emailOtpExpiresAt; }
    public LocalDateTime getEmailOtpLastSentAt() { return emailOtpLastSentAt; }
    public int getEmailOtpFailedAttempts() { return emailOtpFailedAttempts; }

    public long getAuthVersion() { return authVersion; }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setName(String v) {
        name = v;
    }

    public void setEmail(String v) {
        email = v;
    }

    public void setPassword(String v) {
        password = v;
    }

    public void setRole(Role v) {
        role = v;
    }

    public void setEmailVerified(boolean v) { emailVerified = v; }
    public void setEmailOtpHash(String v) { emailOtpHash = v; }
    public void setEmailOtpPurpose(String v) { emailOtpPurpose = v; }
    public void setEmailOtpExpiresAt(LocalDateTime v) { emailOtpExpiresAt = v; }
    public void setEmailOtpLastSentAt(LocalDateTime v) { emailOtpLastSentAt = v; }
    public void setEmailOtpFailedAttempts(int v) { emailOtpFailedAttempts = v; }

    public void setAuthVersion(long v) { authVersion = v; }
}
