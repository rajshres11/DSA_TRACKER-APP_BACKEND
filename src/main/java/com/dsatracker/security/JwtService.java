package com.dsatracker.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration-ms}")
    private long expiration;

    private SecretKey key() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generate(String email) {
        return generate(email, 0);
    }

    public String generate(String email, long tokenVersion) {
        Date now = new Date();
        return Jwts.builder().subject(email).claim("token_version", tokenVersion)
                .issuedAt(now).expiration(new Date(now.getTime() + expiration))
                .signWith(key()).compact();
    }

    public String subject(String token) {
        return Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload().getSubject();
    }

    public long tokenVersion(String token) {
        var claims = Jwts.parser().verifyWith(key()).build().parseSignedClaims(token).getPayload();
        Number version = claims.get("token_version", Number.class);
        return version == null ? 0 : version.longValue();
    }
}
