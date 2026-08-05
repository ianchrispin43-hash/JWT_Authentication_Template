# Validation Groups - Advanced Pattern

## Overview
Validation groups allow different validation rules for the same DTO in different contexts (create vs update, etc.).

---

## 1. Define Validation Group Interfaces

```java
package com.yourcompany.yourapp.validation;

/**
 * Validation group for CREATE operations
 */
public interface OnCreate {
}

/**
 * Validation group for UPDATE operations
 */
public interface OnUpdate {
}

/**
 * Validation group for partial updates (PATCH)
 */
public interface OnPartialUpdate {
}
```

---

## 2. Apply Groups to DTO

```java
package com.yourcompany.yourapp.dto;

import com.yourcompany.yourapp.validation.OnCreate;
import com.yourcompany.yourapp.validation.OnUpdate;
import jakarta.validation.constraints.*;

public record UserDto(
    // ID: null on create, required on update
    @Null(groups = OnCreate.class, message = "ID must be null when creating a new user")
    @NotNull(groups = OnUpdate.class, message = "ID is required when updating")
    Long id,
    
    // Email: always required
    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "Email is required")
    @Email(groups = {OnCreate.class, OnUpdate.class}, message = "Email must be valid")
    String email,
    
    // Password: required on create, not allowed on update (use separate endpoint)
    @NotBlank(groups = OnCreate.class, message = "Password is required")
    @Size(min = 8, groups = OnCreate.class, message = "Password must be at least 8 characters")
    @Null(groups = OnUpdate.class, message = "Use /change-password endpoint to update password")
    String password,
    
    // First name: always required
    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "First name is required")
    String firstName,
    
    // Last name: always required
    @NotBlank(groups = {OnCreate.class, OnUpdate.class}, message = "Last name is required")
    String lastName
) {
}
```

---

## 3. Use Groups in Controller

```java
package com.yourcompany.yourapp.controller;

import com.yourcompany.yourapp.dto.UserDto;
import com.yourcompany.yourapp.validation.OnCreate;
import com.yourcompany.yourapp.validation.OnUpdate;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * Create new user
     * Validates: id = null, password required
     */
    @PostMapping
    public ResponseEntity<UserDto> createUser(
            @Validated(OnCreate.class) @RequestBody UserDto userDto) {
        UserDto created = userService.create(userDto);
        return ResponseEntity.ok(created);
    }
    
    /**
     * Update existing user
     * Validates: id required, password = null
     */
    @PutMapping("/{id}")
    public ResponseEntity<UserDto> updateUser(
            @PathVariable Long id,
            @Validated(OnUpdate.class) @RequestBody UserDto userDto) {
        UserDto updated = userService.update(id, userDto);
        return ResponseEntity.ok(updated);
    }
}
```

---

## 4. Request/Response Examples

### Create User Request (POST /api/v1/users)
```json
{
  "email": "john@example.com",
  "password": "SecurePassword123!",
  "firstName": "John",
  "lastName": "Doe"
}
```
✅ **Valid** - ID is null (as expected), password provided

---

### Create User Request - Invalid
```json
{
  "id": 123,
  "email": "john@example.com",
  "password": "SecurePassword123!",
  "firstName": "John",
  "lastName": "Doe"
}
```
❌ **Invalid** - Returns 400 Bad Request:
```json
{
  "timestamp": "2026-08-04T14:30:00",
  "status": 400,
  "error": "Validation Failed",
  "fieldErrors": [
    {
      "field": "id",
      "rejectedValue": "123",
      "message": "ID must be null when creating a new user"
    }
  ],
  "message": "One or more fields are invalid"
}
```

---

### Update User Request (PUT /api/v1/users/123)
```json
{
  "id": 123,
  "email": "john.updated@example.com",
  "firstName": "John",
  "lastName": "Smith"
}
```
✅ **Valid** - ID provided, no password

---

### Update User Request - Invalid
```json
{
  "id": 123,
  "email": "john.updated@example.com",
  "password": "NewPassword123!",
  "firstName": "John",
  "lastName": "Smith"
}
```
❌ **Invalid** - Returns 400 Bad Request:
```json
{
  "timestamp": "2026-08-04T14:30:00",
  "status": 400,
  "error": "Validation Failed",
  "fieldErrors": [
    {
      "field": "password",
      "rejectedValue": "NewPassword123!",
      "message": "Use /change-password endpoint to update password"
    }
  ],
  "message": "One or more fields are invalid"
}
```

---

## 5. Advanced: Account DTO with Business Rules

```java
public record AccountDto(
    @Null(groups = OnCreate.class)
    @NotNull(groups = OnUpdate.class)
    Long id,
    
    // Account number: generated on create, immutable on update
    @Null(groups = OnCreate.class, message = "Account number is auto-generated")
    @NotBlank(groups = OnUpdate.class, message = "Account number is required")
    String accountNumber,
    
    // Account type: required on create, immutable on update
    @NotNull(groups = OnCreate.class, message = "Account type is required")
    @Null(groups = OnUpdate.class, message = "Account type cannot be changed")
    AccountType accountType,
    
    // Balance: not allowed on create, optional on update
    @Null(groups = OnCreate.class, message = "Initial balance must be zero")
    @DecimalMin(value = "0.00", groups = OnUpdate.class, message = "Balance cannot be negative")
    BigDecimal balance,
    
    // Status: not allowed on create, optional on update
    @Null(groups = OnCreate.class, message = "Status is auto-set to ACTIVE")
    AccountStatus status,
    
    // Customer ID: required on create, immutable on update
    @NotNull(groups = OnCreate.class, message = "Customer ID is required")
    @Null(groups = OnUpdate.class, message = "Cannot transfer account to another customer")
    Long customerId
) {
}
```

**Controller:**
```java
@PostMapping("/accounts")
public ResponseEntity<AccountDto> createAccount(
        @Validated(OnCreate.class) @RequestBody AccountDto accountDto) {
    // Validates: accountNumber=null, accountType required, balance=null, customerId required
    return ResponseEntity.ok(accountService.create(accountDto));
}

@PutMapping("/accounts/{id}")
public ResponseEntity<AccountDto> updateAccount(
        @PathVariable Long id,
        @Validated(OnUpdate.class) @RequestBody AccountDto accountDto) {
    // Validates: id required, accountType=null, customerId=null
    return ResponseEntity.ok(accountService.update(id, accountDto));
}
```

---

## 6. Default Group Pattern

```java
public record ProductDto(
    // Always validated (default group)
    @NotBlank(message = "Name is required")
    String name,
    
    // Only validated on create
    @NotBlank(groups = OnCreate.class, message = "SKU is required")
    String sku,
    
    // Only validated on update
    @NotNull(groups = OnUpdate.class, message = "ID is required")
    Long id
) {
}
```

**Note:** Constraints without `groups` attribute belong to the `Default` group and are validated unless you explicitly specify a group.

---

## 7. Combining Multiple Groups

```java
@PostMapping
public ResponseEntity<UserDto> create(
        @Validated({OnCreate.class, Default.class}) @RequestBody UserDto user) {
    // Validates both OnCreate and Default group constraints
}
```

---

## 8. Custom Group Sequence

```java
@GroupSequence({First.class, Second.class, Default.class})
public interface OrderedValidation {
}

public record ComplexDto(
    @NotNull(groups = First.class)
    String field1,
    
    @Size(min = 5, groups = Second.class)
    String field2,
    
    @Email  // Default group
    String email
) {
}

// Controller
@PostMapping
public ResponseEntity<ComplexDto> create(
        @Validated(OrderedValidation.class) @RequestBody ComplexDto dto) {
    // Validates in order: First, then Second, then Default
    // Stops at first validation failure
}
```

---

## 9. Real-World Example: Transfer DTO

```java
public record TransferRequestDto(
    @NotBlank(groups = {Default.class}, message = "Source account is required")
    @Pattern(regexp = "^ACC\\d+$", groups = {Default.class})
    String fromAccount,
    
    @NotBlank(groups = {Default.class}, message = "Destination account is required")
    @Pattern(regexp = "^ACC\\d+$", groups = {Default.class})
    String toAccount,
    
    @NotNull(groups = {Default.class}, message = "Amount is required")
    @DecimalMin(value = "0.01", groups = {Default.class}, message = "Amount must be positive")
    @DecimalMax(value = "1000000", groups = {Default.class}, message = "Amount exceeds transfer limit")
    BigDecimal amount,
    
    @Size(max = 200, groups = {Default.class}, message = "Description too long")
    String description
) {
    // Custom validation method
    @AssertTrue(message = "Cannot transfer to the same account")
    public boolean isDifferentAccounts() {
        return fromAccount == null || toAccount == null || !fromAccount.equals(toAccount);
    }
}
```

---

## 10. Validation Groups vs Custom Validators

### Use Validation Groups When:
- Different validation rules for same DTO in different contexts
- Clear separation between create/update/patch operations
- Simple rule changes based on operation type

### Use Custom Validators When:
- Complex business logic validation
- Cross-field validation
- Database lookups required for validation
- Validation logic too complex for annotations

---

## 11. Testing Validation Groups

```java
@SpringBootTest
class UserDtoValidationTest {
    
    private Validator validator;
    
    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }
    
    @Test
    void createUser_withId_shouldFail() {
        UserDto dto = new UserDto(
            123L,  // ID provided
            "john@example.com",
            "Password123!",
            "John",
            "Doe"
        );
        
        Set<ConstraintViolation<UserDto>> violations = 
            validator.validate(dto, OnCreate.class);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("id")));
    }
    
    @Test
    void updateUser_withoutId_shouldFail() {
        UserDto dto = new UserDto(
            null,  // ID missing
            "john@example.com",
            null,  // Password correctly null
            "John",
            "Doe"
        );
        
        Set<ConstraintViolation<UserDto>> violations = 
            validator.validate(dto, OnUpdate.class);
        
        assertFalse(violations.isEmpty());
        assertTrue(violations.stream()
            .anyMatch(v -> v.getPropertyPath().toString().equals("id")));
    }
}
```

---

## 12. Checklist

When using validation groups:

- [ ] Created marker interfaces for groups (OnCreate, OnUpdate, etc.)
- [ ] Applied groups to DTO fields appropriately
- [ ] Used `@Validated` (not `@Valid`) in controller
- [ ] Documented which group validates what
- [ ] Tested each group's validation rules
- [ ] Considered using Default group for always-required fields
- [ ] Provided clear error messages per group
- [ ] Avoided overly complex group hierarchies

---

**Standard:** Enterprise Production-Ready  
**Last Updated:** August 4, 2026
