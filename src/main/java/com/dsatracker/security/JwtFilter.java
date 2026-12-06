package com.dsatracker.security;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import com.dsatracker.repository.UserRepository;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UserRepository users;

    public JwtFilter(JwtService j, UserRepository u) {
        jwt = j;
        users = u;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String h = req.getHeader("Authorization");
        if (h != null && h.startsWith("Bearer ")) {
            try {
                String token = h.substring(7);
                String email = jwt.subject(token);
                if (SecurityContextHolder.getContext().getAuthentication() == null) {
                    var account = users.findByEmail(email).orElse(null);
                    if (account == null || account.getAuthVersion() != jwt.tokenVersion(token)) {
                        res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                        return;
                    }
                    var auth = new UsernamePasswordAuthenticationToken(
                            org.springframework.security.core.userdetails.User.withUsername(account.getEmail())
                                    .password(account.getPassword()).roles(account.getRole().name()).build(),
                            null,
                            org.springframework.security.core.authority.AuthorityUtils.createAuthorityList(
                                    "ROLE_" + account.getRole().name()));
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            } catch (Exception ignored) {
            }
        }
        chain.doFilter(req, res);
    }
}
