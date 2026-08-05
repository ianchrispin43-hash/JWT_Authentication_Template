# API Versioning Strategy

## Overview
This document outlines the API versioning strategy for maintaining backward compatibility while evolving the API.

---

## 1. Why Version Your API?

### Benefits:
- **Backward Compatibility** - Existing clients continue working when you make changes
- **Gradual Migration** - Give clients time to upgrade
- **Clear Communication** - Version number indicates breaking vs non-breaking changes
- **Multiple Versions** - Support different client needs simultaneously

### When to Version:
- ✅ Removing or renaming fields
- ✅ Changing field types
- ✅ Changing validation rules (stricter)
- ✅ Changing response structure
- ✅ Removing endpoints
- ❌ Adding optional fields (non-breaking)
- ❌ Adding new endpoints (non-breaking)
- ❌ Bug fixes (non-breaking)

---

## 2. Chosen Strategy: URL Path Versioning

### Format: `/api/v{version}/{resource}`

**Examples:**
- `/api/v1/auth/login`
- `/api/v1/accounts`
- `/api/v2/accounts` (new version)

### Why URL Path Versioning?
- ✅ **Visible** - Version clear in URL
- ✅ **Simple** - Easy to understand and implement
- ✅ **Cacheable** - Different versions = different URLs
- ✅ **Browser-friendly** - Works in browser address bar
- ✅ **Documentation-friendly** - Clear API docs per version

### Alternatives (Not Recommended):
- **Header Versioning** - `Accept: application/vnd.company.v1+json` - More complex
- **Query Parameter** - `/api/accounts?version=1` - Clutters URLs
- **Domain** - `v1.api.company.com` - DNS overhead

---

## 3. Implementation

### Controller Structure
```java
@RestController
@RequestMapping("/api/v1/auth")
public class AuthControllerV1 {
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        // v1 implementation
    }
}

@RestController
@RequestMapping("/api/v2/auth")
public class AuthControllerV2 {
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDtoV2> login(@Valid @RequestBody LoginRequestDtoV2 request) {
        // v2 implementation with breaking changes
    }
}
```

---

## 4. Versioning DTOs

### Keep Versions Separate
```
dto/
├── v1/
│   ├── AuthResponseDto.java
│   ├── LoginRequestDto.java
│   └── RegisterRequestDto.java
└── v2/
    ├── AuthResponseDto.java  (modified)
    ├── LoginRequestDto.java  (modified)
    └── RegisterRequestDto.java
```

### Example: Breaking Change in v2
```java
// v1/AuthResponseDto.java
public record AuthResponseDto(
    String message,
    Long userId,
    String fullName,
    String accessToken
) {
}

// v2/AuthResponseDto.java
public record AuthResponseDto(
    boolean success,        // NEW: explicit success flag
    String message,
    UserInfo user,         // CHANGED: grouped user data
    TokenInfo tokens       // CHANGED: separate token object
) {
    public record UserInfo(
        Long id,
        String fullName,
        String email
    ) {}
    
    public record TokenInfo(
        String accessToken,
        String tokenType,
        long expiresIn
    ) {}
}
```

---

## 5. Service Layer Reuse

```java
@Service
public class AuthService {
    
    // Shared business logic
    public Customer authenticate(String identifier, String password) {
        // Core authentication logic (version-independent)
    }
    
    // v1-specific method
    public AuthResponseDtoV1 loginV1(LoginRequestDtoV1 request) {
        Customer customer = authenticate(request.identifier(), request.password());
        return mapToV1Response(customer);
    }
    
    // v2-specific method
    public AuthResponseDtoV2 loginV2(LoginRequestDtoV2 request) {
        Customer customer = authenticate(request.identifier(), request.password());
        return mapToV2Response(customer);
    }
}
```

**Key Principle:** Share business logic, version only the API contract (controllers + DTOs).

---

## 6. Deprecation Process

### Step 1: Announce Deprecation
```java
@RestController
@RequestMapping("/api/v1/accounts")
@Deprecated  // Mark entire controller as deprecated
public class AccountControllerV1 {
    
    /**
     * @deprecated Use v2 endpoint instead. This endpoint will be removed in version 3.0
     */
    @Deprecated
    @GetMapping
    public ResponseEntity<List<AccountDto>> getAccounts() {
        // Add deprecation header
        HttpHeaders headers = new HttpHeaders();
        headers.add("X-API-Deprecated", "true");
        headers.add("X-API-Sunset", "2027-01-01");  // Date when it will be removed
        headers.add("X-API-Replacement", "/api/v2/accounts");
        
        return ResponseEntity.ok()
                .headers(headers)
                .body(accounts);
    }
}
```

### Step 2: Migration Period
- **Minimum 6 months** - Give clients time to migrate
- **Clear documentation** - Migration guide from v1 to v2
- **Support both versions** - Run v1 and v2 simultaneously

### Step 3: Remove Old Version
- **Sunset date** - Announce well in advance
- **Return 410 Gone** - When removed, return proper status code
- **Redirect** - Optionally redirect to new version with 301

---

## 7. Version Lifecycle

### Typical Timeline
```
Month 0:  Release v1
Month 12: Release v2, deprecate v1
Month 18: Remove v1 (6 month migration period)
Month 24: Release v3, deprecate v2
Month 30: Remove v2
```

### Version Support Policy
- **Current version** - Full support, new features
- **Previous version** - Bug fixes only, no new features
- **Deprecated version** - Critical security fixes only
- **Sunset version** - No support, removed

---

## 8. Non-Breaking Changes (No Version Bump)

### You CAN do without versioning:
1. **Add optional fields** to responses
```java
// v1 - Original
public record UserDto(String name, String email) {}

// v1 - Enhanced (non-breaking)
public record UserDto(
    String name,
    String email,
    @JsonInclude(JsonInclude.Include.NON_NULL)
    String phone  // Optional, clients can ignore
) {}
```

2. **Add new endpoints**
```
POST /api/v1/auth/login     (existing)
POST /api/v1/auth/refresh   (new - non-breaking)
```

3. **Accept optional fields** in requests
```java
public record UpdateUserDto(
    String name,
    String email,
    String phone  // NEW optional field
) {}
```

4. **Relax validation** (make stricter validation looser)
```java
// Before: @Size(min = 10)
// After:  @Size(min = 5)  // Less strict = non-breaking
```

---

## 9. Breaking Changes (Requires Version Bump)

### You MUST version when:
1. **Remove fields** from responses
```java
// BREAKING: "fullName" field removed
public record UserDto(String name, String email) {}
```

2. **Rename fields**
```java
// BREAKING: "userId" renamed to "id"
public record UserDto(Long id, String name) {}
```

3. **Change field types**
```java
// BREAKING: userId changed from String to Long
public record UserDto(Long userId, String name) {}
```

4. **Make optional fields required**
```java
// BREAKING: phone was optional, now required
@NotBlank String phone
```

5. **Remove or rename endpoints**
```
DELETE /api/v1/users/{id}  // BREAKING: endpoint removed
```

6. **Change HTTP methods**
```
// BREAKING: Changed from POST to PUT
PUT /api/v1/users  // was POST
```

---

## 10. API Gateway Versioning

```java
@Configuration
public class ApiVersionConfig {
    
    @Bean
    public RouterFunction<ServerResponse> routeV1() {
        return route()
                .path("/api/v1/**", builder -> builder
                        .filter(addVersionHeader("v1"))
                        .nest(routes -> routes
                                // v1 routes
                        )
                )
                .build();
    }
    
    private HandlerFilterFunction<ServerResponse, ServerResponse> addVersionHeader(String version) {
        return (request, next) -> {
            ServerResponse response = next.handle(request);
            return ServerResponse.from(response)
                    .header("X-API-Version", version)
                    .build();
        };
    }
}
```

---

## 11. Client SDK Versioning

### Package Structure
```
company-api-client/
├── v1/
│   ├── AuthClient.java
│   ├── AccountClient.java
│   └── models/
└── v2/
    ├── AuthClient.java
    ├── AccountClient.java
    └── models/
```

### Usage
```java
// Client explicitly chooses version
import com.company.api.v1.AuthClient;

AuthClient client = new AuthClient("https://api.company.com");
client.login(credentials);
```

---

## 12. Testing Multiple Versions

```java
@SpringBootTest
class AuthControllerTests {
    
    @Test
    void testLoginV1() {
        // Test v1 endpoint
        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(APPLICATION_JSON)
                .content(v1LoginRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists());
    }
    
    @Test
    void testLoginV2() {
        // Test v2 endpoint
        mockMvc.perform(post("/api/v2/auth/login")
                .contentType(APPLICATION_JSON)
                .content(v2LoginRequest))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokens.accessToken").exists());
    }
}
```

---

## 13. Documentation

### Swagger/OpenAPI per Version
```java
@Configuration
public class SwaggerConfig {
    
    @Bean
    public GroupedOpenApi publicApiV1() {
        return GroupedOpenApi.builder()
                .group("v1")
                .pathsToMatch("/api/v1/**")
                .build();
    }
    
    @Bean
    public GroupedOpenApi publicApiV2() {
        return GroupedOpenApi.builder()
                .group("v2")
                .pathsToMatch("/api/v2/**")
                .build();
    }
}
```

**Result:** Separate Swagger UI pages for each version
- `http://localhost:8080/swagger-ui.html?urls.primaryName=v1`
- `http://localhost:8080/swagger-ui.html?urls.primaryName=v2`

---

## 14. Migration Guide Template

```markdown
# Migration Guide: v1 → v2

## Breaking Changes

### 1. AuthResponseDto Structure Changed
**v1:**
```json
{
  "message": "Login successful",
  "userId": 123,
  "fullName": "John Doe",
  "accessToken": "eyJ..."
}
```

**v2:**
```json
{
  "success": true,
  "message": "Login successful",
  "user": {
    "id": 123,
    "fullName": "John Doe",
    "email": "john@example.com"
  },
  "tokens": {
    "accessToken": "eyJ...",
    "tokenType": "Bearer",
    "expiresIn": 900
  }
}
```

**Migration Code:**
```javascript
// v1
const token = response.accessToken;
const userId = response.userId;

// v2
const token = response.tokens.accessToken;
const userId = response.user.id;
```

## Timeline
- **2026-08-01**: v2 released, v1 deprecated
- **2027-02-01**: v1 will be removed (6 month window)
```

---

## 15. Best Practices

### ✅ DO:
1. Version from day one (`/api/v1/`)
2. Keep versions independent (separate controllers, DTOs)
3. Share business logic across versions
4. Document breaking changes clearly
5. Give minimum 6 months migration period
6. Return deprecation headers
7. Test all supported versions
8. Version client SDKs

### ❌ DON'T:
1. Don't version too frequently
2. Don't support more than 2-3 versions simultaneously
3. Don't make breaking changes without versioning
4. Don't reuse DTOs across versions with breaking changes
5. Don't remove old versions without warning
6. Don't version for non-breaking changes

---

## 16. Quick Reference

| Scenario | Action |
|----------|--------|
| Add optional response field | ✅ No version bump |
| Add new endpoint | ✅ No version bump |
| Accept new optional request field | ✅ No version bump |
| Relax validation | ✅ No version bump (maybe) |
| Remove response field | ❌ Requires version bump |
| Rename field | ❌ Requires version bump |
| Change field type | ❌ Requires version bump |
| Make field required | ❌ Requires version bump |
| Remove endpoint | ❌ Requires version bump |
| Stricter validation | ❌ Requires version bump |

---

**Standard:** Enterprise Production-Ready  
**Last Updated:** August 4, 2026
