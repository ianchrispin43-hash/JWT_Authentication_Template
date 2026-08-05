package com.BANK.bankapi.controller;

import com.BANK.bankapi.dto.AuthResponseDto;
import com.BANK.bankapi.dto.LoginRequestDto;
import com.BANK.bankapi.dto.RegisterRequestDto;
import com.BANK.bankapi.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class AuthController {

    private final AuthService authService;

    // Refresh token cookie name
    private static final String REFRESH_TOKEN_COOKIE = "refreshToken";
    // Refresh token expiration (7 days in seconds)
    private static final int REFRESH_TOKEN_COOKIE_MAX_AGE = 7 * 24 * 60 * 60;
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponseDto> register(
            @Valid @RequestBody RegisterRequestDto request,
            HttpServletResponse response) {
        
        AuthResponseDto authResponse = authService.register(request);
        
        // Generate and set refresh token as HttpOnly cookie
        String refreshToken = authService.generateRefreshToken(authResponse.email());
        setRefreshTokenCookie(response, refreshToken);
        
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(
            @Valid @RequestBody LoginRequestDto request,
            HttpServletResponse response) {
        
        AuthResponseDto authResponse = authService.login(request);
        
        // Generate and set refresh token as HttpOnly cookie
        String refreshToken = authService.generateRefreshToken(authResponse.email());
        setRefreshTokenCookie(response, refreshToken);
        
        return ResponseEntity.ok(authResponse);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<Map<String, String>> refreshToken(
            @CookieValue(name = REFRESH_TOKEN_COOKIE, required = false) String refreshToken,
            HttpServletResponse response) {
        
        if (refreshToken == null || refreshToken.isBlank()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Refresh token not found"));
        }
        
        // Generate new access token using refresh token
        String newAccessToken = authService.refreshAccessToken(refreshToken);
        
        // 🔄 REFRESH TOKEN ROTATION (Security Best Practice)
        // Generate a NEW refresh token and invalidate the old one
        String email = authService.extractEmailFromToken(refreshToken);
        String newRefreshToken = authService.generateRefreshToken(email);
        
        // Update the HttpOnly cookie with the new refresh token
        setRefreshTokenCookie(response, newRefreshToken);
        
        return ResponseEntity.ok(Map.of(
                "accessToken", newAccessToken,
                "message", "Access token refreshed successfully"
        ));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletResponse response) {
        // Clear refresh token cookie
        clearRefreshTokenCookie(response);
        
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    /**
     * Set refresh token as HttpOnly cookie
     */
    private void setRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE, refreshToken);
        cookie.setHttpOnly(true);  // Prevents JavaScript access (XSS protection)
        cookie.setSecure(false);   // Set to true in production with HTTPS
        cookie.setPath("/");       // Available to all paths
        cookie.setMaxAge(REFRESH_TOKEN_COOKIE_MAX_AGE);  // 7 days
        response.addCookie(cookie);
    }

    /**
     * Clear refresh token cookie (logout)
     */
    private void clearRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE, null);
        cookie.setHttpOnly(true);
        cookie.setSecure(false);   // Set to true in production with HTTPS
        cookie.setPath("/");
        cookie.setMaxAge(0);  // Delete immediately
        response.addCookie(cookie);
    }
}