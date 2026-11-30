package com.dsatracker.service.impl;

import com.dsatracker.service.*;
import com.dsatracker.dto.AuthDtos.*;
import com.dsatracker.entity.*;
import com.dsatracker.repository.*;
import com.dsatracker.security.*;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class AuthServiceImpl implements AuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthServiceImpl(UserRepository u, PasswordEncoder e, JwtService j) {
        users = u;
        encoder = e;
        jwt = j;
    }

    public AuthResponse register(RegisterRequest r) {
        if (users.existsByEmail(r.email()))
            throw new IllegalArgumentException("Email already registered");
        User u = users.save(new User(r.name(), r.email(), encoder.encode(r.password()), Role.USER));
        return new AuthResponse(jwt.generate(u.getEmail()), u.getName(), u.getEmail(), u.getRole().name());
    }

    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(r.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!encoder.matches(r.password(), u.getPassword()))
            throw new IllegalArgumentException("Invalid email or password");
        return new AuthResponse(jwt.generate(u.getEmail()), u.getName(), u.getEmail(), u.getRole().name());
    }
}