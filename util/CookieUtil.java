package com.yourcompany.auth.util;

import com.yourcompany.auth.config.CookieProperties;
import jakarta.servlet.http.Cookie;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

/**
 * Cookie Utility for Secure Cookie Management
 * Uses framework-native ResponseCookie with automatic security flags
 * Provides CSRF protection via SameSite attribute
 */
@Component
public class CookieUtil {

    private final CookieProperties cookieProperties;

    public CookieUtil(CookieProperties cookieProperties) {
        this.cookieProperties = cookieProperties;
    }

    /**
     * Create a secure refresh token cookie with all security flags
     * @param token The refresh token value
     * @return ResponseCookie with HttpOnly, Secure, SameSite flags
     */
    public ResponseCookie createRefreshTokenCookie(String token) {
        return ResponseCookie.from(cookieProperties.getRefreshTokenName(), token)
                .httpOnly(cookieProperties.isHttpOnly())    // Prevents XSS attacks
                .secure(cookieProperties.isSecure())        // HTTPS only in production
                .path(cookieProperties.getPath())           // Available on all paths
                .maxAge(cookieProperties.getRefreshTokenMaxAge())
                .sameSite(cookieProperties.getSameSite())   // Prevents CSRF attacks
                .domain(cookieProperties.getDomain())       // Set domain in production
                .build();
    }

    /**
     * Create an expired cookie to clear the refresh token
     * @return ResponseCookie with maxAge=0 to delete the cookie
     */
    public ResponseCookie createExpiredRefreshTokenCookie() {
        return ResponseCookie.from(cookieProperties.getRefreshTokenName(), "")
                .httpOnly(cookieProperties.isHttpOnly())
                .secure(cookieProperties.isSecure())
                .path(cookieProperties.getPath())
                .maxAge(0)  // Expires immediately
                .sameSite(cookieProperties.getSameSite())
                .domain(cookieProperties.getDomain())
                .build();
    }

    /**
     * Extract cookie value by name from array of cookies
     * @param cookies Array of cookies from request
     * @param cookieName Name of the cookie to extract
     * @return Cookie value or null if not found
     */
    public String extractCookieValue(Cookie[] cookies, String cookieName) {
        if (cookies == null) {
            return null;
        }
        
        for (Cookie cookie : cookies) {
            if (cookieName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        
        return null;
    }
}
