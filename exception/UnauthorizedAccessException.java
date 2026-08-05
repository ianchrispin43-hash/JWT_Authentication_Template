package com.BANK.bankapi.exception;

/**
 * Exception thrown when a user attempts to access a resource they don't own
 * 
 * Example scenarios:
 * - User tries to transfer money from another user's account
 * - User tries to view another user's transaction history
 * - User tries to modify another user's profile
 * 
 * Returns HTTP 403 Forbidden
 */
public class UnauthorizedAccessException extends RuntimeException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}
