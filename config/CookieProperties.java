package com.yourcompany.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Cookie Configuration Properties
 * Manages secure cookie settings with profile-based overrides
 * 
 * Usage in application.properties:
 * app.cookie.refresh-token-name=refreshToken
 * app.cookie.secure=false  (true in production)
 * app.cookie.same-site=Lax  (Strict in production)
 */
@Configuration
@ConfigurationProperties(prefix = "app.cookie")
public class CookieProperties {

    private String refreshTokenName = "refreshToken";
    private int refreshTokenMaxAge = 604800; // 7 days in seconds
    private boolean httpOnly = true;
    private boolean secure = false; // Set to true in production (HTTPS)
    private String sameSite = "Lax"; // Use "Strict" in production
    private String path = "/";
    private String domain;

    // Getters and Setters
    public String getRefreshTokenName() {
        return refreshTokenName;
    }

    public void setRefreshTokenName(String refreshTokenName) {
        this.refreshTokenName = refreshTokenName;
    }

    public int getRefreshTokenMaxAge() {
        return refreshTokenMaxAge;
    }

    public void setRefreshTokenMaxAge(int refreshTokenMaxAge) {
        this.refreshTokenMaxAge = refreshTokenMaxAge;
    }

    public boolean isHttpOnly() {
        return httpOnly;
    }

    public void setHttpOnly(boolean httpOnly) {
        this.httpOnly = httpOnly;
    }

    public boolean isSecure() {
        return secure;
    }

    public void setSecure(boolean secure) {
        this.secure = secure;
    }

    public String getSameSite() {
        return sameSite;
    }

    public void setSameSite(String sameSite) {
        this.sameSite = sameSite;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }
}
