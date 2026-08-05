# DTO Patterns - Best Practices

## Overview
This document provides standard patterns for Data Transfer Objects (DTOs) used in API requests and responses.

---

## 1. Java Records for DTOs

### Why Records?
- Immutable by default
- Automatic getters
- Automatic equals(), hashCode(), toString()
- Concise syntax
- Perfect for DTOs

### Basic Record DTO
```java
package com.yourcompany.yourapp.dto;

import jakarta.validation.constraints.*;

public record LoginRequestDto(
    @NotBlank(message = "Email or phone is required")
    String identifier,
    
    @NotBlank(message = "Password is required")
    String password
) {
}
```

---

## 2. Request DTO Patterns

### Pattern A: Simple Request
```java
public record DepositRequestDto(
    @NotBlank(message = "Account number is required")
    @Pattern(regexp = "^ACC\\d+$", message = "Invalid account number format")
    String account,
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    BigDecimal amount
) {
}
```

### Pattern B: Complex Request with Validation
```java
public record RegisterRequestDto(
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 30, message = "First name must be between 2 and 30 characters")
    @Pattern(
        regexp = "^[a-zA-Z\\s'-]+$",
        message = "First name can only contain letters, spaces, hyphens, and apostrophes"
    )
    String firstName,
    
    @NotBlank(message = "Email is required")
    @Pattern(
        regexp = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$",
        message = "Please provide a valid email address"
    )
    String email,
    
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
        message = "Password must contain uppercase, lowercase, digit, and special character"
    )
    String password,
    
    @NotNull(message = "Account type is required")
    AccountType accountType,
    
    Integer maturityPeriodMonths  // Optional field
) {
}
```

---

## 3. Response DTO Patterns

### Pattern A: Simple Response
```java
public record AuthResponseDto(
    String message,
    Long userId,
    String fullName,
    String email,
    Gender gender,
    String accessToken
) {
}
```

### Pattern B: Response with Factory Methods
```java
public record TransferResponseDto(
    boolean success,
    String message,
    String transactionId,
    String fromAccount,
    String toAccount,
    BigDecimal amount,
    BigDecimal previousBalance,
    BigDecimal newBalance,
    String description,
    LocalDateTime timestamp
) {
    // Factory method for successful transfer
    public static TransferResponseDto success(
            String transactionId,
            String fromAccount,
            String toAccount,
            BigDecimal amount,
            BigDecimal previousBalance,
            BigDecimal newBalance,
            String description) {
        return new TransferResponseDto(
                true,
                "Transfer successful",
                transactionId,
                fromAccount,
                toAccount,
                amount,
                previousBalance,
                newBalance,
                description,
                LocalDateTime.now()
        );
    }
    
    // Factory method for failed transfer
    public static TransferResponseDto failure(String errorMessage) {
        return new TransferResponseDto(
                false,
                errorMessage,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                LocalDateTime.now()
        );
    }
}
```

### Pattern C: Response with Helper Methods
```java
public record AccountInquiryResponseDto(
    boolean found,
    String accountNumber,
    String accountHolderName,
    String accountType,
    String status
) {
    // Factory method when account is found
    public static AccountInquiryResponseDto found(
            String accountNumber,
            String accountHolderName,
            String accountType,
            String status) {
        return new AccountInquiryResponseDto(
                true,
                accountNumber,
                accountHolderName,
                accountType,
                status
        );
    }
    
    // Factory method when account is not found
    public static AccountInquiryResponseDto notFound(String accountNumber) {
        return new AccountInquiryResponseDto(
                false,
                accountNumber,
                null,
                null,
                null
        );
    }
    
    // Helper method
    public boolean isActive() {
        return found && "ACTIVE".equals(status);
    }
}
```

---

## 4. Error Response Pattern

```java
public record ErrorResponseDto(
    LocalDateTime timestamp,
    int status,
    String error,
    List<FieldErrorDetailDto> fieldErrors,
    String message
) {
}

public record FieldErrorDetailDto(
    String field,
    String rejectedValue,
    String message
) {
}
```

**Usage in GlobalExceptionHandler:**
```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ErrorResponseDto> handleValidationErrors(MethodArgumentNotValidException ex) {
    List<FieldErrorDetailDto> fieldErrors = ex.getBindingResult()
            .getFieldErrors()
            .stream()
            .map(fieldError -> new FieldErrorDetailDto(
                    fieldError.getField(),
                    fieldError.getRejectedValue() != null ? fieldError.getRejectedValue().toString() : null,
                    fieldError.getDefaultMessage()
            ))
            .collect(Collectors.toList());

    ErrorResponseDto response = new ErrorResponseDto(
            LocalDateTime.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Validation Failed",
            fieldErrors,
            "One or more fields are invalid"
    );
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
}
```

---

## 5. Pagination Response Pattern

```java
public record PageResponseDto<T>(
    List<T> content,
    int pageNumber,
    int pageSize,
    long totalElements,
    int totalPages,
    boolean first,
    boolean last
) {
    // Factory method from Spring Page
    public static <T> PageResponseDto<T> from(Page<T> page) {
        return new PageResponseDto<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}
```

**Usage:**
```java
@GetMapping("/transactions")
public ResponseEntity<PageResponseDto<TransactionResponseDto>> getTransactions(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size) {
    
    Pageable pageable = PageRequest.of(page, size);
    Page<Transaction> transactionPage = transactionService.getTransactions(pageable);
    
    // Map entities to DTOs
    Page<TransactionResponseDto> dtoPage = transactionPage.map(TransactionResponseDto::from);
    
    return ResponseEntity.ok(PageResponseDto.from(dtoPage));
}
```

---

## 6. Nested DTOs Pattern

```java
public record DashboardResponseDto(
    Long customerId,
    String fullName,
    List<AccountSummaryResponseDto> accounts
) {
}

public record AccountSummaryResponseDto(
    Long id,
    String accountNumber,
    String accountType,
    BigDecimal balance,
    String status,
    Integer maturityPeriodMonths,
    LocalDate maturityDate
) {
}
```

---

## 7. DTO Mapping from Entity

### Pattern A: Static Factory Method
```java
public record TransactionResponseDto(
    Long id,
    String type,
    BigDecimal amount,
    String status,
    LocalDateTime createdAt
) {
    // Map from entity
    public static TransactionResponseDto from(Transaction transaction) {
        return new TransactionResponseDto(
                transaction.getId(),
                transaction.getType().name(),
                transaction.getAmount(),
                transaction.getStatus().name(),
                transaction.getCreatedAt()
        );
    }
}
```

**Usage:**
```java
// Single entity
Transaction transaction = transactionRepository.findById(id).orElseThrow();
TransactionResponseDto dto = TransactionResponseDto.from(transaction);

// List of entities
List<Transaction> transactions = transactionRepository.findAll();
List<TransactionResponseDto> dtos = transactions.stream()
        .map(TransactionResponseDto::from)
        .toList();
```

### Pattern B: Mapper Service (Complex Mapping)
```java
@Component
public class TransactionMapper {
    
    public TransactionResponseDto toDto(Transaction transaction) {
        return new TransactionResponseDto(
                transaction.getId(),
                transaction.getType().name(),
                transaction.getAmount(),
                transaction.getStatus().name(),
                transaction.getCreatedAt(),
                transaction.getAccount().getAccountNumber(),  // Nested access
                transaction.getTargetAccount() != null ? 
                    transaction.getTargetAccount().getAccountNumber() : null
        );
    }
    
    public List<TransactionResponseDto> toDtoList(List<Transaction> transactions) {
        return transactions.stream()
                .map(this::toDto)
                .toList();
    }
}
```

---

## 8. Validation Groups Pattern

```java
public interface OnCreate {
}

public interface OnUpdate {
}

public record UserDto(
    @Null(groups = OnCreate.class, message = "ID must be null when creating")
    @NotNull(groups = OnUpdate.class, message = "ID is required when updating")
    Long id,
    
    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "Name is required")
    String name,
    
    @NotBlank(groups = OnCreate.class, message = "Password is required when creating")
    @Null(groups = OnUpdate.class, message = "Use password change endpoint to update password")
    String password
) {
}
```

**Usage in Controller:**
```java
@PostMapping
public ResponseEntity<UserDto> create(@Validated(OnCreate.class) @RequestBody UserDto user) {
    // id must be null, password required
}

@PutMapping("/{id}")
public ResponseEntity<UserDto> update(@Validated(OnUpdate.class) @RequestBody UserDto user) {
    // id required, password must be null
}
```

---

## 9. Optional Fields Handling

```java
public record UpdateAccountRequestDto(
    Optional<String> email,
    Optional<String> phone,
    Optional<AccountStatus> status
) {
    // Constructor that handles null -> Optional.empty()
    public UpdateAccountRequestDto {
        email = Optional.ofNullable(email).flatMap(e -> e);
        phone = Optional.ofNullable(phone).flatMap(p -> p);
        status = Optional.ofNullable(status).flatMap(s -> s);
    }
}
```

**Usage in Service:**
```java
public void updateAccount(Long id, UpdateAccountRequestDto dto) {
    Account account = accountRepository.findById(id).orElseThrow();
    
    // Only update if present
    dto.email().ifPresent(account::setEmail);
    dto.phone().ifPresent(account::setPhone);
    dto.status().ifPresent(account::setStatus);
    
    accountRepository.save(account);
}
```

---

## 10. API Response Wrapper Pattern

```java
public record ApiResponse<T>(
    boolean success,
    String message,
    T data,
    LocalDateTime timestamp
) {
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, "Success", data, LocalDateTime.now());
    }
    
    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, LocalDateTime.now());
    }
    
    public static <T> ApiResponse<T> error(String message) {
        return new ApiResponse<>(false, message, null, LocalDateTime.now());
    }
}
```

**Usage:**
```java
@GetMapping("/{id}")
public ResponseEntity<ApiResponse<UserDto>> getUser(@PathVariable Long id) {
    UserDto user = userService.findById(id);
    return ResponseEntity.ok(ApiResponse.success(user));
}

@PostMapping
public ResponseEntity<ApiResponse<UserDto>> createUser(@Valid @RequestBody UserDto user) {
    UserDto created = userService.create(user);
    return ResponseEntity.ok(ApiResponse.success("User created successfully", created));
}
```

---

## 11. Enum Handling in DTOs

```java
public enum AccountType {
    CHECKING,
    SAVINGS,
    INVESTMENT
}

public record CreateAccountDto(
    @NotNull(message = "Account type is required")
    AccountType accountType,  // Jackson automatically handles enum conversion
    
    Integer maturityPeriodMonths
) {
}
```

**JSON Request:**
```json
{
  "accountType": "SAVINGS",
  "maturityPeriodMonths": 12
}
```

**Invalid enum value automatically returns 400 Bad Request with clear message.**

---

## 12. Date/Time Handling

```java
public record TransactionResponseDto(
    Long id,
    BigDecimal amount,
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    LocalDateTime createdAt,  // Formatted in response
    
    @JsonFormat(pattern = "yyyy-MM-dd")
    LocalDate maturityDate  // Date only
) {
}
```

**JSON Response:**
```json
{
  "id": 123,
  "amount": 100.50,
  "createdAt": "2026-08-04 14:30:00",
  "maturityDate": "2027-08-04"
}
```

---

## 13. Conditional Fields Pattern

```java
public record AccountDto(
    String accountNumber,
    BigDecimal balance,
    String accountType,
    
    // Only included for SAVINGS accounts
    @JsonInclude(JsonInclude.Include.NON_NULL)
    Integer maturityPeriodMonths,
    
    @JsonInclude(JsonInclude.Include.NON_NULL)
    LocalDate maturityDate
) {
}
```

**JSON Response (Checking Account):**
```json
{
  "accountNumber": "ACC123",
  "balance": 1000.00,
  "accountType": "CHECKING"
}
```

**JSON Response (Savings Account):**
```json
{
  "accountNumber": "ACC456",
  "balance": 5000.00,
  "accountType": "SAVINGS",
  "maturityPeriodMonths": 12,
  "maturityDate": "2027-08-04"
}
```

---

## 14. Complete DTO Example

```java
package com.yourcompany.yourapp.dto;

import com.yourcompany.yourapp.model.AccountType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for opening a new account
 * 
 * Validation rules:
 * - Account type is required
 * - Maturity period required only for SAVINGS accounts
 * - Maturity period must be between 1-60 months if provided
 */
public record OpenAccountRequestDto(
    @NotNull(message = "Account type is required")
    AccountType accountType,
    
    @Min(value = 1, message = "Maturity period must be at least 1 month")
    @Max(value = 60, message = "Maturity period cannot exceed 60 months")
    Integer maturityPeriodMonths,
    
    @DecimalMin(value = "0.00", message = "Initial deposit cannot be negative")
    BigDecimal initialDeposit
) {
    // Custom validation logic
    public void validate() {
        if (accountType == AccountType.SAVINGS && maturityPeriodMonths == null) {
            throw new IllegalArgumentException("Maturity period is required for savings accounts");
        }
        if (accountType != AccountType.SAVINGS && maturityPeriodMonths != null) {
            throw new IllegalArgumentException("Maturity period is only applicable to savings accounts");
        }
    }
}

/**
 * DTO for account creation response
 */
public record AccountCreatedResponseDto(
    String accountNumber,
    BigDecimal balance,
    String accountType,
    Integer maturityPeriodMonths,
    LocalDate maturityDate,
    Long daysRemaining
) {
    // Factory method from entity
    public static AccountCreatedResponseDto from(Account account) {
        return new AccountCreatedResponseDto(
                account.getAccountNumber(),
                account.getBalance(),
                account.getAccountType().name(),
                account.getMaturityPeriodMonths(),
                account.getMaturityDate(),
                calculateDaysRemaining(account.getMaturityDate())
        );
    }
    
    private static Long calculateDaysRemaining(LocalDate maturityDate) {
        if (maturityDate == null) {
            return null;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), maturityDate);
    }
}
```

---

## 15. DTO Checklist

When creating a DTO, ensure:

- [ ] Uses Java record (immutable)
- [ ] Has appropriate validation annotations
- [ ] Has clear, descriptive field names
- [ ] Has JavaDoc explaining purpose
- [ ] Has factory methods for complex construction
- [ ] Has proper date/time formatting
- [ ] Has @JsonInclude for optional fields
- [ ] Doesn't expose sensitive data (passwords, secrets)
- [ ] Matches API contract documentation
- [ ] Has meaningful validation messages

---

**Standard:** Enterprise Production-Ready  
**Last Updated:** August 4, 2026
