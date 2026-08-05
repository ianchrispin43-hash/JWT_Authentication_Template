package com.yourcompany.auth.security;

import com.yourcompany.auth.config.JwtProperties;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;

/**
 * JWT Service - Enterprise Standard
 * 
 * UPDATED: Now uses JwtProperties instead of @Value annotations
 * Benefits:
 * - Type-safe configuration
 * - Profile-based settings (dev/prod)
 * - Zero hardcoded values
 * - Easy to test
 * 
 * Replace your old JwtService.java with this file and rename to JwtService.java
 */
@Service
public class JwtService_UPDATED {

    private final JwtProperties jwtProperties;
    private SecretKey key;

    public JwtService_UPDATED(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    /**
     * Initialize the secret key after properties are injected
     * This runs once when the service is created
     */
    @PostConstruct
    private void init() {
        this.key = Keys.hmacShaKeyFor(jwtProperties.getSecretKey().getBytes());
    }

    /**
     * Generate Access Token (short-lived, 15 minutes)
     * Used for API authentication
     */
    public String generateAccessToken(String email) {
        return Jwts.builder()
                .subject(email)
                .claim("type", "access")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtProperties.getAccessTokenExpiration()))
                .signWith(key)
                .compact();
    }

    /**
     * Generate Refresh Token (long-lived, 7 days)
     * Used to get new access tokens
     */
    public String generateRefreshToken(String email) {
        return Jwts.builder()
                .subject(email)
                .claim("type", "refresh")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + jwtProperties.getRefreshTokenExpiration()))
                .signWith(key)
                .compact();
    }

    /**
     * Extract email from any token (access or refresh)
     */
    public String extractEmail(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * Extract token type (access or refresh)
     */
    public String extractTokenType(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("type", String.class);
    }

    /**
     * Validate any token (access or refresh)
     */
    public boolean isTokenValid(String token) {
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validate that the token is specifically an access token
     */
    public boolean isAccessToken(String token) {
        try {
            String type = extractTokenType(token);
            return "access".equals(type);
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Validate that the token is specifically a refresh token
     */
    public boolean isRefreshToken(String token) {
        try {
            String type = extractTokenType(token);
            return "refresh".equals(type);
        } catch (Exception e) {
            return false;
        }
    }
}
