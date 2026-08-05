package com.yourcompany.auth.util;

import com.yourcompany.auth.config.JwtProperties;
import org.springframework.stereotype.Component;

/**
 * JWT Token Extraction Utility
 * Handles extraction of JWT tokens from Authorization headers
 * Eliminates magic numbers and hardcoded strings
 */
@Component
public class JwtTokenExtractor {

    private final JwtProperties jwtProperties;

    public JwtTokenExtractor(JwtProperties jwtProperties) {
        this.jwtProperties = jwtProperties;
    }

    /**
     * Extract JWT token from Authorization header
     * @param authorizationHeader The Authorization header value
     * @return JWT token or null if header is invalid
     */
    public String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            return null;
        }

        String prefix = jwtProperties.getTokenPrefix();
        if (!authorizationHeader.startsWith(prefix)) {
            return null;
        }

        return authorizationHeader.substring(prefix.length()).trim();
    }

    /**
     * Check if Authorization header is present and valid format
     * @param authorizationHeader The Authorization header value
     * @return true if valid, false otherwise
     */
    public boolean hasValidAuthorizationHeader(String authorizationHeader) {
        return authorizationHeader != null 
                && authorizationHeader.startsWith(jwtProperties.getTokenPrefix());
    }

    /**
     * Get the Authorization header name from configuration
     * @return Header name (typically "Authorization")
     */
    public String getHeaderName() {
        return jwtProperties.getHeaderName();
    }
}
