package com.BANK.bankapi.service;

import com.BANK.bankapi.security.JwtService;
import com.BANK.bankapi.dto.AuthResponseDto;
import com.BANK.bankapi.dto.LoginRequestDto;
import com.BANK.bankapi.dto.RegisterRequestDto;
import com.BANK.bankapi.exception.DuplicateCustomerException;
import com.BANK.bankapi.exception.DuplicatePhoneException;
import com.BANK.bankapi.exception.InvalidCredentialsException;
import com.BANK.bankapi.exception.UserNotFoundException;
import com.BANK.bankapi.model.Customer;
import com.BANK.bankapi.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService implements IAuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    
    private final CustomerRepository customerRepository;
    private final AccountService accountService;
    private  final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(CustomerRepository customerRepository, AccountService accountService, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.customerRepository = customerRepository;
        this.accountService = accountService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional
    public AuthResponseDto register(RegisterRequestDto request) {
        log.info("Registration attempt for email: {}", request.email());

        String normalizedPhone = normalizePhoneIfPhone(request.phone());
        String normalizedEmail = normalizeEmail(request.email());

        // Check for duplicate email
        if (customerRepository.existsByEmail(normalizedEmail)) {
            log.warn("Registration failed: Email already exists - {}", normalizedEmail);
            throw new DuplicateCustomerException("An account with this email already exists. Please login instead.");
        }

        // Check for duplicate National ID
        if (customerRepository.existsByNationalId(request.nationalId())) {
            log.warn("Registration failed: National ID already exists - {}", request.nationalId());
            throw new DuplicateCustomerException("An account with this National ID already exists.");
        }

        // Check for duplicate Phone
        if (customerRepository.existsByPhone(normalizedPhone)) {
            log.warn("Registration failed: Phone number already exists - {}", normalizedPhone);
            throw new DuplicatePhoneException("This phone number is already registered.");
        }

        Customer customer = new Customer();

        customer.setFirstName(request.firstName());
        customer.setMiddleName(request.middleName());
        customer.setLastName(request.lastName());
        customer.setEmail(normalizedEmail);
        customer.setPhone(normalizedPhone);
        customer.setGender(request.gender());
        customer.setNationalId(request.nationalId());
        customer.setPassword(passwordEncoder.encode(request.password()));

        try {
            Customer savedCustomer = customerRepository.save(customer);
            log.info("Customer registered successfully: ID={}, Email={}", savedCustomer.getId(), savedCustomer.getEmail());

            // Create initial account for the customer
            accountService.createAccountForCustomer(savedCustomer, request.accountType(), request.maturityPeriodMonths());
            
            // Generate access token (short-lived, 15 min)
            String accessToken = jwtService.generateAccessToken(savedCustomer.getEmail());
            
            return new AuthResponseDto(
                    "Customer registered successfully!",
                    savedCustomer.getId(),
                    savedCustomer.getFirstName() + " " + savedCustomer.getLastName(),
                    savedCustomer.getEmail(),
                    savedCustomer.getGender(),
                    accessToken
            );
        } catch (Exception unexpectedError) {
            log.error("Registration failed for email: {}", normalizedEmail, unexpectedError);
            throw unexpectedError;
        }
    }

    @Override
    public AuthResponseDto login(LoginRequestDto request) {
        log.info("Login attempt for identifier: {}", request.identifier());
        
        String normalizedIdentifier = normalizePhoneIfPhone(request.identifier());
        if (normalizedIdentifier != null && normalizedIdentifier.contains("@")) {
            normalizedIdentifier = normalizeEmail(normalizedIdentifier);
        }

        final String finalIdentifier = normalizedIdentifier;
        Customer customer = customerRepository.findByEmailIgnoreCaseOrPhone(normalizedIdentifier, normalizedIdentifier)
                .orElseThrow(() -> {
                    log.warn("Login failed: User not found - {}", finalIdentifier);
                    return new UserNotFoundException("Invalid email/phone or password");
                });

        if (!passwordEncoder.matches(request.password(),customer.getPassword())) {
            log.warn("Login failed: Invalid password for user - {}", normalizedIdentifier);
            throw new InvalidCredentialsException("Invalid email/phone or password");
        }

        log.info("Login successful for user: ID={}, Email={}", customer.getId(), customer.getEmail());
        
        // Generate access token (short-lived, 15 min)
        String accessToken = jwtService.generateAccessToken(customer.getEmail());
        
        return new AuthResponseDto(
                "Login successful!",
                customer.getId(),
                customer.getFirstName() + " " + customer.getLastName(),
                customer.getEmail(),
                customer.getGender(),
                accessToken
        );
    }

    /**
     * Refresh access token using refresh token from cookie
     */
    @Override
    public String refreshAccessToken(String refreshToken) {
        log.info("Refresh token request");
        // Validate refresh token
        if (!jwtService.isTokenValid(refreshToken)) {
            log.warn("Invalid refresh token");
            throw new InvalidCredentialsException("Invalid or expired refresh token");
        }
        // Ensure it's actually a refresh token (not an access token)
        if (!jwtService.isRefreshToken(refreshToken)) {
            log.warn("Token is not a refresh token");
            throw new InvalidCredentialsException("Invalid token type");
        }
        // Extract email and generate new access token
        String email = jwtService.extractEmail(refreshToken);
        // Verify user still exists
        customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> {
                    log.warn("User not found for refresh token: {}", email);
                    return new UserNotFoundException("User not found");
                });
        
        log.info("Access token refreshed for user: {}", email);
        return jwtService.generateAccessToken(email);
    }

    /**
     * Generate refresh token for a user
     */
    @Override
    public String generateRefreshToken(String email) {
        return jwtService.generateRefreshToken(email);
    }

    /**
     * Extract email from token (used for refresh token rotation)
     */
    @Override
    public String extractEmailFromToken(String token) {
        return jwtService.extractEmail(token);
    }

    /**
     * Validate token and return user info
     * Throws exception if token is invalid
     */
    @Override
    public Map<String, Object> validateToken(String token) {
        // Check if token is valid
        if (!jwtService.isTokenValid(token)) {
            throw new InvalidCredentialsException("Invalid or expired token");
        }
        
        // Check if it's an access token (not refresh token)
        if (!jwtService.isAccessToken(token)) {
            throw new InvalidCredentialsException("Invalid token type");
        }
        
        // Extract email
        String email = jwtService.extractEmail(token);
        
        // Verify user still exists
        Customer customer = customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        
        // Return user info
        return Map.of(
            "email", customer.getEmail(),
            "userId", customer.getId(),
            "fullName", customer.getFirstName() + " " + customer.getLastName()
        );
    }

    private String normalizePhoneIfPhone(String identifier) {
        if (identifier == null) {
            return null;
        }
        String trimmed = identifier.trim();

        if (trimmed.matches("^0[17]\\d{8}$")) {
            return "+254" + trimmed.substring(1);
        }
        if (trimmed.matches("^254[17]\\d{8}$")) {
            return "+" + trimmed;
        }

        return trimmed;
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase();
    }
}