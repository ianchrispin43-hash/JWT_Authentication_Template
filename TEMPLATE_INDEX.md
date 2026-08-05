# JWT Authentication Template - Documentation Index

## 📚 Quick Navigation

### 🚀 Getting Started
- **README.md** - Overview and quick start guide
- **SETUP_GUIDE.md** - Detailed setup instructions

### 📖 Core Documentation
- **QUICK_REFERENCE.md** - Quick reference for common patterns
- **DOMAIN_MODEL_EXPLAINED.md** - Where does logic go? Entity vs Service

### 🎨 Pattern Guides
- **ENTITY_PATTERNS.md** - Entity best practices and examples
- **REPOSITORY_PATTERNS.md** - Repository pattern examples
- **DTO_PATTERNS.md** - DTO patterns and validation
- **VALIDATION_GROUPS_EXAMPLE.md** - Validation groups usage

### 🏗️ Architecture
- **API_VERSIONING_STRATEGY.md** - API versioning approach

### 🧪 Testing
- **TESTING.md** - Testing strategies and examples

---

## 📁 Template Structure

```
JWT_Authentication_Template/
├── config/                 # Configuration classes
├── controller/             # REST controllers
├── dto/                    # Data Transfer Objects
├── exception/              # Custom exceptions and handlers
├── model/                  # Domain entities
├── repository/             # Data access layer
├── security/               # Security configuration
├── service/                # Business logic
├── util/                   # Utility classes
├── application.properties  # Development config
├── application-prod.properties  # Production config
└── logback-spring.xml      # Logging configuration
```

---

## 🎯 Documentation Purpose

| Document | Purpose | When to Read |
|----------|---------|--------------|
| **README.md** | Overview & setup | Start here |
| **SETUP_GUIDE.md** | Detailed setup | Implementing in project |
| **QUICK_REFERENCE.md** | Quick lookup | During development |
| **DOMAIN_MODEL_EXPLAINED.md** | Architecture concepts | Before implementing business logic |
| **ENTITY_PATTERNS.md** | Entity examples | Creating new entities |
| **REPOSITORY_PATTERNS.md** | Data access examples | Creating repositories |
| **DTO_PATTERNS.md** | DTO examples | Creating DTOs |
| **API_VERSIONING_STRATEGY.md** | API design | Planning API endpoints |
| **TESTING.md** | Test examples | Writing tests |

---

## 🔑 Key Components

### Security Features
- JWT token generation and validation
- Password encryption with BCrypt
- Cookie-based authentication
- CORS configuration
- Method-level security (@PreAuthorize)

### Enterprise Patterns
- Rich Domain Model (business logic in entities)
- Service interfaces (IAuthService)
- Configuration properties classes
- Utility helpers (JwtTokenExtractor, CookieUtil)
- Audit fields (createdAt, updatedAt)
- Optimistic locking (@Version)
- Soft delete support

### Best Practices
- API versioning (/v1/)
- Profile-based configuration (dev/prod)
- Comprehensive exception handling
- Structured logging (logback)
- Input validation (Jakarta Validation)
- DTO pattern (separation of concerns)

---

## 💡 Quick Tips

**Starting a New Project?**
1. Read README.md
2. Follow SETUP_GUIDE.md
3. Reference QUICK_REFERENCE.md as you go

**Adding New Features?**
1. Check DOMAIN_MODEL_EXPLAINED.md (where does logic go?)
2. Use ENTITY_PATTERNS.md for entity examples
3. Use DTO_PATTERNS.md for DTO examples
4. Reference REPOSITORY_PATTERNS.md for queries

**Implementing Business Logic?**
1. Read DOMAIN_MODEL_EXPLAINED.md first
2. Follow the "Tell, Don't Ask" principle
3. Put entity-specific logic in entities
4. Put orchestration logic in services

---

## 📝 Template Philosophy

This template follows **enterprise-grade patterns**:

### Rich Domain Model
- Entities have behavior, not just data
- Business logic lives in entities when it's about the entity itself
- Services orchestrate, entities calculate

### Configuration-Driven
- Zero hardcoded values
- Profile-based settings (dev/prod)
- Externalized configuration

### Security-First
- Method-level security
- JWT with secure cookies
- Password encryption
- CORS protection

### Maintainability
- Clear separation of concerns
- Single responsibility principle
- Consistent naming conventions
- Comprehensive documentation

---

## 🎓 Learning Path

**Beginner:**
1. README.md → Overview
2. SETUP_GUIDE.md → Get it running
3. QUICK_REFERENCE.md → Basic patterns

**Intermediate:**
4. DOMAIN_MODEL_EXPLAINED.md → Architecture concepts
5. ENTITY_PATTERNS.md → Entity best practices
6. DTO_PATTERNS.md → DTO patterns

**Advanced:**
7. API_VERSIONING_STRATEGY.md → API design
8. VALIDATION_GROUPS_EXAMPLE.md → Advanced validation
9. TESTING.md → Test strategies

---

## ✅ What's Included

- ✅ JWT authentication with cookies
- ✅ User registration and login
- ✅ Password encryption
- ✅ Role-based authorization
- ✅ Configuration properties pattern
- ✅ Exception handling
- ✅ Audit fields
- ✅ Optimistic locking
- ✅ API versioning
- ✅ Profile-based config
- ✅ Comprehensive logging
- ✅ Input validation
- ✅ Rich domain model support
- ✅ Enterprise patterns

---

## 🚀 Ready to Start?

1. **New to the template?** → Start with **README.md**
2. **Implementing?** → Follow **SETUP_GUIDE.md**
3. **Need a pattern?** → Check **QUICK_REFERENCE.md**
4. **Architectural question?** → Read **DOMAIN_MODEL_EXPLAINED.md**

---

**All documentation is designed to be practical and example-driven!** 🎯
