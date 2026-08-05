# Domain Model: Where Does Logic Go?

## 🎯 The Core Question

**"How do I decide what goes in the Model vs Service?"**

This is THE most important architectural decision in object-oriented design.

---

## 📖 The Concept: Tell, Don't Ask

### Analogy: Restaurant

**❌ Bad Way (Ask Pattern):**
```
You: "Chef, do you have flour?"
Chef: "Yes, 2kg"
You: "Give me the flour and eggs"
*You make the pizza yourself*
```

**✅ Good Way (Tell Pattern):**
```
You: "Chef, make me a pizza"
*Chef decides what ingredients, Chef makes it*
```

---

## 🤔 When to Decide: The Rule

### Ask These Questions:

**Question 1: Does this logic require ONLY data from ONE entity?**
- ✅ YES → Put in Entity
- ❌ NO → Put in Service

**Question 2: Is this a RULE about the entity itself?**
- ✅ YES → Put in Entity
- ❌ NO → Put in Service

**Question 3: Would this logic apply EVERYWHERE this entity is used?**
- ✅ YES → Put in Entity
- ❌ NO → Put in Service

---

## 📋 Decision Matrix

| Logic | Goes In | Why |
|-------|---------|-----|
| **"Balance can't be negative"** | Entity | Rule about the account itself |
| **"Deposit must be positive"** | Entity | Rule about the account itself |
| **"Withdraw requires sufficient balance"** | Entity | Rule about the account itself |
| **"Password must be hashed"** | Entity | Rule about the user itself |
| **"Email must be unique"** | Repository/Service | Database constraint check |
| **"Find user by email"** | Repository | Data access logic |
| **"Check if user is authenticated"** | Service | Involves authentication context |
| **"Save to database"** | Service | Infrastructure concern |
| **"Log the action"** | Service | Cross-cutting concern |
| **"Send notification"** | Service | External system integration |

---

## 🎯 The Pattern: Entity vs Service Responsibilities

### Entity Responsibilities:
```java
✅ changePassword(oldPassword, newPassword)  // Change my own state
✅ isPasswordCorrect(password)               // Answer questions about myself
✅ activate()                                // Change my own status
✅ deactivate()                              // Change my own status
✅ getEmail()                                // Reveal my state (read-only)
❌ save()                                    // I don't save myself to DB
❌ findByEmail()                             // I don't search for myself
❌ sendEmail()                               // I don't send emails
```

### Service Responsibilities:
```java
✅ findUser()             // Look up entities
✅ verifyToken()          // Check authorization
✅ saveUser()             // Persist to database
✅ handleErrors()         // Exception handling
✅ logActivity()          // Audit logging
✅ orchestrate()          // Coordinate multiple entities
❌ hashPassword()         // That's Entity's job (if it's about the entity state)
❌ validateEmail()        // That's Entity's job (if it's an entity rule)
```

---

## 💡 Real-World Examples

### Example 1: Password Change

**❌ BEFORE (Anemic Model):**
```java
// Service doing everything
public void changePassword(User user, String oldPassword, String newPassword) {
    if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
        throw new InvalidPasswordException("Current password is incorrect");
    }
    
    if (newPassword.length() < 8) {
        throw new InvalidPasswordException("Password too short");
    }
    
    String hashedPassword = passwordEncoder.encode(newPassword);
    user.setPassword(hashedPassword);
    userRepository.save(user);
}
```

**✅ AFTER (Rich Model):**
```java
// Entity (User.java)
public void changePassword(String oldPassword, String newPassword, PasswordEncoder encoder) {
    if (!encoder.matches(oldPassword, this.password)) {
        throw new InvalidPasswordException("Current password is incorrect");
    }
    
    if (newPassword.length() < 8) {
        throw new InvalidPasswordException("Password must be at least 8 characters");
    }
    
    this.password = encoder.encode(newPassword);
}

// Service (UserService.java)
public void changePassword(String email, String oldPassword, String newPassword) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new UserNotFoundException("User not found"));
    
    user.changePassword(oldPassword, newPassword, passwordEncoder);
    userRepository.save(user);
}
```

---

### Example 2: Account Status

**❌ BEFORE (Anemic Model):**
```java
// Service manipulating entity state
public void suspendAccount(String userId) {
    User user = userRepository.findById(userId).orElseThrow();
    user.setStatus(UserStatus.SUSPENDED);
    user.setSuspendedAt(LocalDateTime.now());
    user.setSuspensionReason("Policy violation");
    userRepository.save(user);
}
```

**✅ AFTER (Rich Model):**
```java
// Entity (User.java)
public void suspend(String reason) {
    if (this.status == UserStatus.DELETED) {
        throw new IllegalStateException("Cannot suspend deleted account");
    }
    this.status = UserStatus.SUSPENDED;
    this.suspendedAt = LocalDateTime.now();
    this.suspensionReason = reason;
}

// Service (UserService.java)
public void suspendAccount(String userId, String reason) {
    User user = userRepository.findById(userId).orElseThrow();
    user.suspend(reason);
    userRepository.save(user);
}
```

---

## 🚫 Why NOT in Service?

### Scenario: 3 Services Need to Update Status

**With Logic in Service (Bad):**
```java
// AuthService.java
public void deactivateUser(...) {
    user.setStatus(UserStatus.INACTIVE);
    user.setDeactivatedAt(LocalDateTime.now());  // Might forget this!
}

// AdminService.java
public void suspendUser(...) {
    user.setStatus(UserStatus.SUSPENDED);
    // Forgot to set suspendedAt! BUG!
}

// CleanupService.java
public void deleteUser(...) {
    user.setStatus(UserStatus.DELETED);
    user.setDeletedAt(LocalDateTime.now());
}
```

**With Logic in Entity (Good):**
```java
// Entity has methods for each state transition
public void deactivate() {
    this.status = UserStatus.INACTIVE;
    this.deactivatedAt = LocalDateTime.now();
}

public void suspend(String reason) {
    this.status = UserStatus.SUSPENDED;
    this.suspendedAt = LocalDateTime.now();
    this.suspensionReason = reason;
}

// All services use the same methods
authService: user.deactivate();  // ✅ Always correct
adminService: user.suspend(reason);  // ✅ Always correct
```

---

## 📚 The Concept Names

What you're learning:

1. **Tell, Don't Ask** - Don't ask for data to make decisions
2. **Rich Domain Model** - Entities have behavior, not just data
3. **Encapsulation** - Hide internal state, expose behavior
4. **Single Responsibility** - Each class has ONE reason to change
5. **Domain-Driven Design (DDD)** - Model mirrors business domain

---

## ✅ Summary: The Rule

### Entity Gets Logic When:
1. ✅ It's about **my own state** (status, password, etc.)
2. ✅ It's a **business rule about me** (password requirements)
3. ✅ It **always applies** no matter who uses me
4. ✅ It only needs **my own data** to decide

### Service Gets Logic When:
1. ✅ It **coordinates multiple entities**
2. ✅ It **accesses external systems** (database, email, etc.)
3. ✅ It requires **context** (who's logged in, what's the time, etc.)
4. ✅ It's about **orchestration** not calculation

---

## 🎯 Bottom Line

**The Pattern:**

**Entity (Rich Model):** "I know my own rules and can change my own state"
**Service (Orchestrator):** "I coordinate entities, handle infrastructure, and manage workflows"

**When to use Rich Model:**
- Complex business rules
- Banking, e-commerce, user management
- Anywhere data integrity is critical

**Benefits:**
- ✅ Impossible to bypass validation
- ✅ No code duplication
- ✅ Easy to test
- ✅ Single source of truth

---

**Now you understand where logic belongs!** 🎉
