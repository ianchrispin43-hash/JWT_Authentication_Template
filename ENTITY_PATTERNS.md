# Entity Patterns - Best Practices

## Overview
This document provides standard patterns for creating JPA entities with proper equals(), hashCode(), and toString() implementations.

---

## 1. Basic Entity Pattern

### Example: User Entity

```java
@Entity
@Table(name = "users")
public class User extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String firstName;
    
    @Column(nullable = false)
    private String lastName;
    
    @Column(nullable = false)
    private String password;
    
    @Enumerated(EnumType.STRING)
    private Role role;
    
    // Constructor
    public User() {
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    // DO NOT provide setId() - let JPA manage it
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    // ... other getters/setters
    
    // ===== CRITICAL: equals(), hashCode(), toString() =====
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        User user = (User) o;
        
        // Use business key (unique field) instead of ID
        return Objects.equals(email, user.email);
    }
    
    @Override
    public int hashCode() {
        // Use business key (unique field) instead of ID
        return Objects.hash(email);
    }
    
    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", role=" + role +
                '}';
    }
}
```

---

## 2. Why equals() and hashCode() Matter

### Problem Without Them
```java
User user1 = new User();
user1.setEmail("john@example.com");

User user2 = new User();
user2.setEmail("john@example.com");

Set<User> users = new HashSet<>();
users.add(user1);
users.add(user2);

System.out.println(users.size()); // ❌ 2 (WRONG! Should be 1)
```

### Solution With Proper Implementation
```java
// With equals() and hashCode() based on email:
System.out.println(users.size()); // ✅ 1 (CORRECT!)
```

---

## 3. equals() and hashCode() Rules

### ✅ DO:
1. **Use business keys** - Fields that uniquely identify the entity (email, username, accountNumber)
2. **Use immutable fields** - Fields that don't change after creation
3. **Use non-null fields** - Fields that are always set
4. **Keep them consistent** - If two objects are equal, their hash codes MUST be equal

### ❌ DON'T:
1. **Don't use @Id field** - IDs are null for new entities, breaks collection behavior
2. **Don't use mutable fields** - Fields that change will break collections
3. **Don't use relationships** - Causes N+1 queries and circular references
4. **Don't mix ID and business keys** - Choose one strategy

---

## 4. Common Patterns

### Pattern A: Single Unique Business Key
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    
    Account account = (Account) o;
    return Objects.equals(accountNumber, account.accountNumber);
}

@Override
public int hashCode() {
    return Objects.hash(accountNumber);
}
```

**Use when:** Entity has a natural unique identifier (email, username, accountNumber)

---

### Pattern B: Composite Business Key
```java
@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    
    Transaction tx = (Transaction) o;
    return Objects.equals(account, tx.account) &&
           Objects.equals(createdAt, tx.createdAt) &&
           Objects.equals(amount, tx.amount);
}

@Override
public int hashCode() {
    return Objects.hash(account, createdAt, amount);
}
```

**Use when:** No single unique field, but combination of fields is unique

---

### Pattern C: UUID-Based
```java
@Id
@GeneratedValue(strategy = GenerationType.UUID)
private UUID id = UUID.randomUUID();

@Override
public boolean equals(Object o) {
    if (this == o) return true;
    if (o == null || getClass() != o.getClass()) return false;
    
    Entity entity = (Entity) o;
    return Objects.equals(id, entity.id);
}

@Override
public int hashCode() {
    return Objects.hash(id);
}
```

**Use when:** Using UUIDs that are generated before persistence (not null)

---

## 5. toString() Best Practices

### Good toString()
```java
@Override
public String toString() {
    return "User{" +
            "id=" + id +
            ", email='" + email + '\'' +
            ", firstName='" + firstName + '\'' +
            ", role=" + role +
            '}';
}
```

**Benefits:**
- Easy debugging
- Readable logs
- No sensitive data (password excluded)
- No relationships (prevents N+1)

### Bad toString()
```java
@Override
public String toString() {
    return "User{" +
            "password='" + password + '\'' +  // ❌ Security issue!
            ", accounts=" + accounts +         // ❌ Lazy load exception!
            '}';
}
```

---

## 6. Complete Entity Example

```java
package com.yourcompany.yourapp.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "accounts")
public class Account extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "account_number", nullable = false, unique = true, updatable = false)
    private String accountNumber;
    
    @Column(nullable = false)
    private BigDecimal balance = BigDecimal.ZERO;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType accountType;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status = AccountStatus.ACTIVE;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;
    
    // Constructors
    public Account() {
    }
    
    public Account(String accountNumber, AccountType accountType) {
        this.accountNumber = accountNumber;
        this.accountType = accountType;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    // No setId() - JPA manages it
    
    public String getAccountNumber() {
        return accountNumber;
    }
    
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }
    
    public BigDecimal getBalance() {
        return balance;
    }
    
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
    
    public AccountType getAccountType() {
        return accountType;
    }
    
    public void setAccountType(AccountType accountType) {
        this.accountType = accountType;
    }
    
    public AccountStatus getStatus() {
        return status;
    }
    
    public void setStatus(AccountStatus status) {
        this.status = status;
    }
    
    public Customer getCustomer() {
        return customer;
    }
    
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }
    
    // ===== equals(), hashCode(), toString() =====
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        Account account = (Account) o;
        return Objects.equals(accountNumber, account.accountNumber);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }
    
    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", accountNumber='" + accountNumber + '\'' +
                ", balance=" + balance +
                ", accountType=" + accountType +
                ", status=" + status +
                '}';
    }
}
```

---

## 7. Testing equals() and hashCode()

```java
@Test
void testEquals() {
    Account account1 = new Account("ACC123456", AccountType.CHECKING);
    Account account2 = new Account("ACC123456", AccountType.CHECKING);
    Account account3 = new Account("ACC789012", AccountType.SAVINGS);
    
    // Reflexive: x.equals(x) should be true
    assertEquals(account1, account1);
    
    // Symmetric: if x.equals(y) then y.equals(x)
    assertEquals(account1, account2);
    assertEquals(account2, account1);
    
    // Different accounts should not be equal
    assertNotEquals(account1, account3);
    
    // Null check
    assertNotEquals(account1, null);
}

@Test
void testHashCode() {
    Account account1 = new Account("ACC123456", AccountType.CHECKING);
    Account account2 = new Account("ACC123456", AccountType.CHECKING);
    
    // Equal objects must have equal hash codes
    assertEquals(account1.hashCode(), account2.hashCode());
}

@Test
void testCollectionBehavior() {
    Account account1 = new Account("ACC123456", AccountType.CHECKING);
    Account account2 = new Account("ACC123456", AccountType.CHECKING);
    
    Set<Account> accounts = new HashSet<>();
    accounts.add(account1);
    accounts.add(account2);
    
    // Should only have 1 account (same business key)
    assertEquals(1, accounts.size());
}
```

---

## 8. Common Mistakes and Fixes

### Mistake 1: Using ID in equals()
```java
// ❌ WRONG
@Override
public boolean equals(Object o) {
    Account account = (Account) o;
    return Objects.equals(id, account.id); // ID is null for new entities!
}
```

**Problem:** New entities have null IDs, breaking collections.

**Fix:** Use business key instead:
```java
// ✅ CORRECT
@Override
public boolean equals(Object o) {
    Account account = (Account) o;
    return Objects.equals(accountNumber, account.accountNumber);
}
```

---

### Mistake 2: Including Password in toString()
```java
// ❌ WRONG
@Override
public String toString() {
    return "User{password='" + password + "'}"; // Security issue!
}
```

**Problem:** Passwords logged in plain text.

**Fix:** Exclude sensitive fields:
```java
// ✅ CORRECT
@Override
public String toString() {
    return "User{email='" + email + "', role=" + role + "}";
}
```

---

### Mistake 3: Including Relationships in equals()
```java
// ❌ WRONG
@Override
public boolean equals(Object o) {
    Account account = (Account) o;
    return Objects.equals(customer, account.customer); // N+1 query!
}
```

**Problem:** Triggers database queries, potential circular references.

**Fix:** Use scalar fields only:
```java
// ✅ CORRECT
@Override
public boolean equals(Object o) {
    Account account = (Account) o;
    return Objects.equals(accountNumber, account.accountNumber);
}
```

---

## 9. Quick Reference

| Scenario | equals() / hashCode() Strategy |
|----------|-------------------------------|
| Entity with email | Use `email` |
| Entity with username | Use `username` |
| Entity with account number | Use `accountNumber` |
| Entity with UUID | Use `id` (UUID generated before persist) |
| Entity without unique field | Use combination of immutable fields |
| Entity with composite key | Use all key fields |

---

## 10. Checklist

When creating a new entity, ensure:

- [ ] Extends `AuditableEntity` for audit fields and optimistic locking
- [ ] Has proper `@Entity` and `@Table` annotations
- [ ] Has `@Id` and generation strategy
- [ ] Has proper column constraints (`nullable`, `unique`, etc.)
- [ ] Has equals() based on business key (not ID)
- [ ] Has hashCode() consistent with equals()
- [ ] Has toString() without sensitive data or relationships
- [ ] No setId() method (JPA manages it)
- [ ] No setCreatedAt() method (audit fields are auto-managed)
- [ ] Proper enum handling with `@Enumerated(EnumType.STRING)`

---

**Standard:** Enterprise Production-Ready  
**Last Updated:** August 4, 2026
