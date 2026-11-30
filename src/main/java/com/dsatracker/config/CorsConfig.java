package com.dsatracker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.*;
import java.util.List;

@Configuration
public class CorsConfig {
    // @Bean
    // CorsConfigurationSource corsConfigurationSource() {
    //     CorsConfiguration c = new CorsConfiguration();
    //     c.setAllowedOriginPatterns(List.of("http://localhost:*", "https://*.vercel.app", "https://*.ngrok-free.app"));
    //     c.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
    //     c.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    //     c.setAllowCredentials(false);
    //     UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
    //     s.registerCorsConfiguration("/**", c);
    //     return s;
    // }
    @Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration c = new CorsConfiguration();
    c.setAllowedOriginPatterns(List.of(
        "https://a2ztracker.vercel.app",
        "https://*.vercel.app",
        "https://a2ztracker.lovable.app",
        "https://*.lovable.app",
        "https://*.ngrok-free.dev",
        "https://*.ngrok-free.app",
        "http://localhost:*"));
    c.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
    c.setAllowedHeaders(List.of("Authorization","Content-Type","ngrok-skip-browser-warning"));
    c.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
    s.registerCorsConfiguration("/**", c);
    return s;
}

}
