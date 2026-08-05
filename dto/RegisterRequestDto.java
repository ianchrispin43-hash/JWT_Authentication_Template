package com.BANK.bankapi.dto;

import com.BANK.bankapi.model.AccountType;
import com.BANK.bankapi.model.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
        @NotBlank(message = "First name is required")
        @Size(min = 2, max = 30, message = "First name must be between {min} and {max} characters ") @Pattern(
                regexp = "^[a-zA-Z\\s'-]+$",
                message = "First name can only contain letters, spaces, hyphens, and apostrophes"
        ) String firstName,


        @Size(max = 50, message = "Middle name must be between {min} and {max} characters ")
        @Pattern(
                regexp = "^[a-zA-Z\\s'-]*$",
                message = "Middle name can only contain letters, spaces, hyphens, and apostrophes"
        ) String middleName,



        @NotBlank(message = "Last name required")
        @Size(min = 2, max = 50, message = "Last name must be between {min} and {max} characters ")
        @Pattern(
                regexp = "^[a-zA-Z\\s'-]+$",
                message = "Last name can only contain letters, spaces, hyphens, and apostrophes"
        ) String lastName,

        @NotBlank(message = "email required")
        @Pattern(
        regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$",
        message = "Please provide a valid email address"
        ) String email,

        @NotBlank(message = "Phone number is required")
        @Pattern(
        regexp = "^(?:\\+254|254|0)([17]\\d{8})$",
        message = "Phone number must be a valid format (e.g., 0712345678, 0112345678, or +254712345678)")
        String phone,

        @NotNull(message = "Gender selection is required") Gender gender,

        @NotNull(message = "Account type is required") AccountType
        accountType,

        Integer maturityPeriodMonths,

        @NotBlank(message = "National ID is required")
        @Pattern(regexp = "^\\d{8}$", message = "National ID must be exactly 8 digits")
        String nationalId,


        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters long")
        @Pattern(
                regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
                message = "Password must contain at least one uppercase letter, one lowercase letter, one digit, and one special character (@$!%*?&)"
        ) String password) {

}