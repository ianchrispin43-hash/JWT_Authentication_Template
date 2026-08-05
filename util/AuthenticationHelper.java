package com.yourcompany.auth.util;

import com.yourcompany.auth.exception.UserNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Authentication Helper Utility
 * Provides easy access to authenticated user information from Security Context
 * Eliminates need to pass user IDs in request parameters/body
 */
@Component
public class AuthenticationHelper {

    /**
     * Get authenticated user's email from security context
     * @return User's email address
     * @throws UserNotFoundException if user is not authenticated
     */
    public String getAuthenticatedUserEmail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UserNotFoundException("User not authenticated");
        }
        
        Object principal = authentication.getPrincipal();
        
        if (principal instanceof String) {
            return (String) principal;
        }
        
        throw new UserNotFoundException("Invalid authentication principal");
    }

    /**
     * Check if user is authenticated
     * @return true if authenticated, false otherwise
     */
    public boolean isAuthenticated() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.isAuthenticated();
    }

    /**
     * Get current authentication object
     * @return Authentication object or null if not authenticated
     */
    public Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
