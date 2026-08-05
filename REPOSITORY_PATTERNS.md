# Repository Patterns - Best Practices

## Overview
This document provides standard patterns for Spring Data JPA repositories with optimized queries, proper projections, and N+1 problem prevention.

---

## 1. Basic Repository Pattern

```java
package com.yourcompany.yourapp.repository;

import com.yourcompany.yourapp.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    // Method naming query - Spring generates implementation
    Optional<User> findByEmail(String email);
    
    Optional<User> findByEmailIgnoreCase(String email);
    
    boolean existsByEmail(String email);
    
    boolean existsByEmailIgnoreCase(String email);
}
```

**Benefits:**
- No implementation needed
- Type-safe queries
- Automatic query generation

---

## 2. Custom Query Methods

### Using @Query for Complex Queries

```java
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    // Simple query
    Optional<Account> findByAccountNumber(String accountNumber);
    
    // Custom JPQL query
    @Query("SELECT a FROM Account a WHERE a.customer.id = :customerId")
    List<Account> findByCustomerId(@Param("customerId") Long customerId);
    
    // Query with multiple conditions
    @Query("SELECT a FROM Account a WHERE a.customer.id = :customerId AND a.status = :status")
    List<Account> findByCustomerIdAndStatus(
        @Param("customerId") Long customerId,
        @Param("status") AccountStatus status
    );
    
    // Count query
    @Query("SELECT COUNT(a) FROM Account a WHERE a.customer.id = :customerId")
    long countByCustomerId(@Param("customerId") Long customerId);
}
```

---

## 3. Preventing N+1 Queries with JOIN FETCH

### ❌ Bad: Causes N+1 Problem
```java
@Query("SELECT a FROM Account a WHERE a.customer.id = :customerId")
List<Account> findByCustomerId(@Param("customerId") Long customerId);
```

**Problem:** When you access `account.getCustomer()`, it triggers separate queries for each account.

```java
List<Account> accounts = accountRepository.findByCustomerId(1L);
for (Account account : accounts) {
    // This line triggers a new query for EACH account!
    String name = account.getCustomer().getFirstName(); 
}
// Result: 1 query to get accounts + N queries to get customers = N+1 queries
```

---

### ✅ Good: Use JOIN FETCH
```java
@Query("SELECT a FROM Account a JOIN FETCH a.customer WHERE a.customer.id = :customerId")
List<Account> findByCustomerId(@Param("customerId") Long customerId);
```

**Benefit:** Loads account and customer in a single query.

```java
List<Account> accounts = accountRepository.findByCustomerId(1L);
for (Account account : accounts) {
    // No additional query - customer already loaded!
    String name = account.getCustomer().getFirstName();
}
// Result: 1 query total
```

---

## 4. Optimized Query for Account Inquiry

```java
@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    /**
     * Optimized query to fetch account with customer in single query
     * Prevents N+1 problem by using JOIN FETCH
     * 
     * Performance: ~50-100ms for simple lookup
     */
    @Query("SELECT a FROM Account a " +
           "JOIN FETCH a.customer " +
           "WHERE a.accountNumber = :accountNumber")
    Optional<Account> findByAccountNumberWithCustomer(@Param("accountNumber") String accountNumber);
}
```

**Use case:** Account name inquiry before transfer

---

## 5. Pagination Queries

### Basic Pagination
```java
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    // Returns Page with pagination metadata
    Page<Transaction> findByAccountId(Long accountId, Pageable pageable);
    
    // Usage:
    // Pageable pageable = PageRequest.of(0, 20, Sort.by("createdAt").descending());
    // Page<Transaction> page = repository.findByAccountId(accountId, pageable);
}
```

### Custom Pageable Query
```java
@Query("SELECT t FROM Transaction t WHERE t.account.id = :accountId OR t.targetAccount.id = :accountId")
Page<Transaction> findAllByAccountInvolved(@Param("accountId") Long accountId, Pageable pageable);
```

---

## 6. Finding Records Across Multiple Fields

### OR Conditions
```java
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // Finds by email OR phone
    Optional<Customer> findByEmailIgnoreCaseOrPhone(String email, String phone);
    
    // Custom query version
    @Query("SELECT c FROM Customer c WHERE LOWER(c.email) = LOWER(:identifier) OR c.phone = :identifier")
    Optional<Customer> findByEmailOrPhone(@Param("identifier") String identifier);
}
```

---

## 7. Existence Checks (Efficient)

```java
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    
    // ✅ Efficient: Only checks existence, doesn't load entity
    boolean existsByEmail(String email);
    
    boolean existsByPhone(String phone);
    
    boolean existsByNationalId(String nationalId);
    
    // ❌ Inefficient: Loads entire entity just to check existence
    // Optional<Customer> findByEmail(String email);
    // if (repository.findByEmail(email).isPresent()) { ... }
}
```

---

## 8. Finding with Date Ranges

```java
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    @Query("SELECT t FROM Transaction t " +
           "WHERE (t.account.id = :accountId OR t.targetAccount.id = :accountId) " +
           "AND t.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY t.createdAt DESC")
    List<Transaction> findByAccountInvolvedAndDateRange(
        @Param("accountId") Long accountId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
```

---

## 9. Filtering by Type/Status

```java
@Query("SELECT t FROM Transaction t " +
       "WHERE (t.account.id = :accountId OR t.targetAccount.id = :accountId) " +
       "AND t.type = :type " +
       "ORDER BY t.createdAt DESC")
List<Transaction> findByAccountInvolvedAndType(
    @Param("accountId") Long accountId,
    @Param("type") TransactionType type
);

@Query("SELECT t FROM Transaction t " +
       "WHERE (t.account.id = :accountId OR t.targetAccount.id = :accountId) " +
       "AND t.status = :status")
List<Transaction> findByAccountInvolvedAndStatus(
    @Param("accountId") Long accountId,
    @Param("status") TransactionStatus status
);
```

---

## 10. Aggregate Queries

### Count
```java
@Query("SELECT COUNT(t) FROM Transaction t " +
       "WHERE t.account.id = :accountId OR t.targetAccount.id = :accountId")
long countByAccountInvolved(@Param("accountId") Long accountId);
```

### Sum
```java
@Query("SELECT SUM(t.amount) FROM Transaction t " +
       "WHERE t.account.id = :accountId " +
       "AND t.type = 'DEPOSIT' " +
       "AND t.status = 'SUCCESS'")
BigDecimal sumDeposits(@Param("accountId") Long accountId);
```

### Group By
```java
@Query("SELECT t.type, COUNT(t) FROM Transaction t " +
       "WHERE t.account.id = :accountId " +
       "GROUP BY t.type")
List<Object[]> countByType(@Param("accountId") Long accountId);
```

---

## 11. Limited Results (Top/First)

```java
// Find most recent 5 transactions
List<Transaction> findTop5ByAccountIdOrderByCreatedAtDesc(Long accountId);

// Find first match
Optional<Transaction> findFirstByAccountIdOrderByCreatedAtDesc(Long accountId);

// Custom limit
@Query(value = "SELECT t FROM Transaction t " +
               "WHERE t.account.id = :accountId OR t.targetAccount.id = :accountId " +
               "ORDER BY t.createdAt DESC")
List<Transaction> findRecentByAccountInvolved(
    @Param("accountId") Long accountId,
    Pageable pageable
);

// Usage: repository.findRecentByAccountInvolved(accountId, PageRequest.of(0, 10));
```

---

## 12. Projections (DTOs)

### Interface-Based Projection
```java
public interface AccountSummary {
    String getAccountNumber();
    BigDecimal getBalance();
    String getAccountType();
}

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    @Query("SELECT a.accountNumber as accountNumber, " +
           "a.balance as balance, " +
           "a.accountType as accountType " +
           "FROM Account a " +
           "WHERE a.customer.id = :customerId")
    List<AccountSummary> findAccountSummariesByCustomerId(@Param("customerId") Long customerId);
}
```

### Class-Based Projection
```java
@Query("SELECT new com.yourcompany.yourapp.dto.AccountSummaryDto(" +
       "a.accountNumber, a.balance, a.accountType) " +
       "FROM Account a " +
       "WHERE a.customer.id = :customerId")
List<AccountSummaryDto> findAccountDtosByCustomerId(@Param("customerId") Long customerId);
```

---

## 13. Native Queries (Last Resort)

```java
@Query(value = "SELECT * FROM accounts WHERE account_number = :accountNumber", 
       nativeQuery = true)
Optional<Account> findByAccountNumberNative(@Param("accountNumber") String accountNumber);
```

**Use only when:**
- Database-specific features needed (PostgreSQL arrays, JSON, etc.)
- Complex joins not expressible in JPQL
- Performance optimization with database hints

**Drawbacks:**
- Not portable across databases
- No entity lifecycle callbacks
- Harder to maintain

---

## 14. Index Hints in Queries

```java
@Entity
@Table(name = "transactions", indexes = {
    @Index(name = "idx_account_created", columnList = "account_id, created_at"),
    @Index(name = "idx_target_account", columnList = "target_account_id"),
    @Index(name = "idx_type_status", columnList = "type, status")
})
public class Transaction extends AuditableEntity {
    // ...
}
```

**Benefits:**
- Faster queries on indexed columns
- Better JOIN performance
- Reduced query execution time

---

## 15. Complete Repository Example

```java
package com.yourcompany.yourapp.repository;

import com.yourcompany.yourapp.model.Transaction;
import com.yourcompany.yourapp.model.TransactionStatus;
import com.yourcompany.yourapp.model.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    
    /**
     * Find all transactions involving an account (as source or target)
     * with pagination support
     * 
     * Use case: Transaction history for an account
     * Performance: Uses composite index (account_id, created_at)
     */
    @Query("SELECT t FROM Transaction t " +
           "WHERE t.account.id = :accountId OR t.targetAccount.id = :accountId " +
           "ORDER BY t.createdAt DESC")
    Page<Transaction> findAllByAccountInvolved(
        @Param("accountId") Long accountId,
        Pageable pageable
    );
    
    /**
     * Filter transactions by type
     * 
     * Use case: Show only deposits or only transfers
     */
    @Query("SELECT t FROM Transaction t " +
           "WHERE (t.account.id = :accountId OR t.targetAccount.id = :accountId) " +
           "AND t.type = :type " +
           "ORDER BY t.createdAt DESC")
    List<Transaction> findByAccountInvolvedAndType(
        @Param("accountId") Long accountId,
        @Param("type") TransactionType type
    );
    
    /**
     * Filter transactions by date range
     * 
     * Use case: Monthly statement generation
     */
    @Query("SELECT t FROM Transaction t " +
           "WHERE (t.account.id = :accountId OR t.targetAccount.id = :accountId) " +
           "AND t.createdAt BETWEEN :startDate AND :endDate " +
           "ORDER BY t.createdAt DESC")
    List<Transaction> findByAccountInvolvedAndDateRange(
        @Param("accountId") Long accountId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    /**
     * Count total transactions for an account
     * 
     * Use case: Pagination metadata
     */
    @Query("SELECT COUNT(t) FROM Transaction t " +
           "WHERE t.account.id = :accountId OR t.targetAccount.id = :accountId")
    long countByAccountInvolved(@Param("accountId") Long accountId);
    
    /**
     * Get recent transactions with limit
     * 
     * Use case: Dashboard "recent activity" widget
     * Performance: Uses LIMIT clause for efficiency
     */
    @Query("SELECT t FROM Transaction t " +
           "WHERE t.account.id = :accountId OR t.targetAccount.id = :accountId " +
           "ORDER BY t.createdAt DESC")
    List<Transaction> findRecentByAccountInvolved(
        @Param("accountId") Long accountId,
        Pageable pageable
    );
}
```

---

## 16. Query Performance Tips

### ✅ DO:
1. Use `JOIN FETCH` for eager loading relationships
2. Use `exists` methods instead of loading full entities
3. Add database indexes on frequently queried columns
4. Use pagination for large result sets
5. Use projections when you don't need full entities
6. Use `@Query` for complex queries instead of method names
7. Test query performance with realistic data volumes

### ❌ DON'T:
1. Don't use `findAll()` without pagination in production
2. Don't load full entities just to check existence
3. Don't use `EAGER` fetch type (prefer `LAZY` + JOIN FETCH)
4. Don't create N+1 queries by accessing lazy-loaded relationships
5. Don't use native queries unless absolutely necessary
6. Don't fetch more data than needed

---

## 17. Testing Repository Queries

```java
@DataJpaTest
class TransactionRepositoryTest {
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private AccountRepository accountRepository;
    
    @Test
    void findAllByAccountInvolved_shouldReturnIncomingAndOutgoingTransactions() {
        // Given
        Account account1 = createAccount("ACC123");
        Account account2 = createAccount("ACC456");
        
        Transaction deposit = createDeposit(account1, new BigDecimal("100"));
        Transaction transfer = createTransfer(account1, account2, new BigDecimal("50"));
        
        transactionRepository.saveAll(List.of(deposit, transfer));
        
        // When
        Pageable pageable = PageRequest.of(0, 10);
        Page<Transaction> result = transactionRepository
            .findAllByAccountInvolved(account1.getId(), pageable);
        
        // Then
        assertEquals(2, result.getTotalElements());
        assertTrue(result.getContent().contains(deposit));
        assertTrue(result.getContent().contains(transfer));
    }
}
```

---

## 18. Query Checklist

When creating a repository query, ensure:

- [ ] Uses `@Query` for complex conditions
- [ ] Uses `JOIN FETCH` when accessing relationships
- [ ] Has appropriate indexes on queried columns
- [ ] Uses pagination for potentially large results
- [ ] Uses `@Param` annotations for parameters
- [ ] Has meaningful method name
- [ ] Returns appropriate type (Optional, List, Page)
- [ ] Includes ORDER BY for consistent results
- [ ] Tested with realistic data volumes
- [ ] No N+1 query problems

---

**Standard:** Enterprise Production-Ready  
**Last Updated:** August 4, 2026
