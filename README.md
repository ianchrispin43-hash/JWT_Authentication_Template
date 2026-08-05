# JWT Authentication Template

Hey, so I got tired of rebuilding authentication every single time I start a new project. Spent a day building this for my banking API and figured I should just save it for next time.

This has everything you need for JWT auth - login, register, token refresh, the whole thing. Just copy it, change some names, and you're good to go.

**Updated August 2026** - Added enterprise standards: stronger password validation, method security, service interfaces, and better code practices.

## What You Get

- Login and registration that works
- JWT tokens (access tokens last 15 min, refresh tokens last 7 days)
- Refresh tokens stored in HttpOnly cookies so JavaScript can't steal them
- Strong password hashing with BCrypt (8+ chars, uppercase, lowercase, digit, special char)
- Token refresh so users don't get logged out every 15 minutes
- A verify endpoint so your frontend can check if tokens are still valid
- Error handling that actually makes sense
- Method-level security support with `@EnableMethodSecurity`
- Service interfaces for better architecture

Basically it's everything I wish I had when I started my last project.

## The Files

**Security (the important stuff)**
- `security/JwtService.java` - Makes JWT tokens and checks if they're valid
- `security/JwtAuthFilter.java` - Runs on every request to verify tokens
- `config/SecurityConfig.java` - Tells Spring Security what to protect (with `@EnableMethodSecurity`)
- `config/PasswordEncoderConfig.java` - Sets up BCrypt for password hashing

**The API**
- `controller/AuthController.java` - All your auth endpoints (login, register, logout, etc)
- `service/IAuthService.java` - Service interface (contract)
- `service/AuthService.java` - The actual logic (password checking, user creation, etc)

**Utilities**
- `util/AuthenticationHelper.java` - Gets authenticated user info
- `util/CookieUtil.java` - Cookie creation helpers
- `util/JwtTokenExtractor.java` - Extracts JWT from requests

**Request/Response Stuff**
- `dto/LoginRequestDto.java` - What you send when logging in
- `dto/RegisterRequestDto.java` - What you send when registering
- `dto/AuthResponseDto.java` - What you get back

**Error Handling**
- `exception/GlobalExceptionHandler.java` - Catches errors and sends proper responses
- A bunch of custom exceptions (InvalidCredentialsException, UserNotFoundException, etc)

**Database**
- `repository/CustomerRepository.java` - Gets users from the database. It's called "Customer" because this came from a banking project but you can rename it to User or whatever.

## How To Use It

Copy everything into your project:

1. **Copy the folders** to `src/main/java/com/yourcompany/yourproject/`

2. **Change package names** - Find and replace `com.BANK.bankapi` with whatever your project uses

3. **Add these to build.gradle:**
```gradle
implementation 'org.springframework.boot:spring-boot-starter-security'
implementation 'io.jsonwebtoken:jjwt-api:0.12.5'
runtimeOnly 'io.jsonwebtoken:jjwt-impl:0.12.6'
runtimeOnly 'io.jsonwebtoken:jjwt-jackson:0.12.5'
```

4. **Add this to application.properties:**
```properties
# JWT stuff
jwt.secret.key=${JWT_SECRET_KEY:change-this-to-something-random}
jwt.access.token.expiration=900000
jwt.refresh.token.expiration=604800000

# Your database
spring.datasource.url=jdbc:postgresql://localhost:5432/yourdb
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD:password}
spring.jpa.hibernate.ddl-auto=update
```

5. **Update CORS in AuthController.java** - Change `http://localhost:5173` to whatever port your frontend uses

6. **Rename stuff if you want:**
   - Customer → User
   - CustomerRepository → UserRepository
   - Update references in AuthService

7. **Test it:**
```
POST /api/auth/register - Sign up
POST /api/auth/login - Login
GET /api/auth/verify - Check if token is valid
POST /api/auth/refresh-token - Get new access token
POST /api/auth/logout - Logout
```

## Customizing It

The registration form has a bunch of banking-specific fields (national ID, account type, etc). You probably don't need those. Just edit `RegisterRequestDto.java` and keep what you need:

```java
public record RegisterRequestDto(
    @NotBlank String firstName,
    @NotBlank String lastName,
    @NotBlank @Email String email,
    
    // Strong password validation (8+ chars, uppercase, lowercase, digit, special char)
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters long")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
        message = "Password must contain at least one uppercase, lowercase, digit, and special character"
    )
    String password
    // your fields here
) {}
```

Then update `AuthService.java` to match. Remove the banking logic (account creation, etc) and just keep the user registration part.

## How It Works

The flow is pretty simple:

1. User registers → Password gets hashed → Saved to database
2. User logs in → Password checked → Two tokens generated
3. Access token sent in response (use this for API calls)
4. Refresh token sent in HttpOnly cookie (frontend can't see it)
5. Access token expires after 15 min
6. Frontend calls /refresh-token to get a new access token
7. Logout clears the refresh cookie

The reason for two tokens is security. Access tokens are short-lived so if someone steals it, they only have 15 minutes. Refresh tokens last longer but are stored in HttpOnly cookies which JavaScript can't access, making them harder to steal.

## Security Stuff

I didn't just throw this together. It has:

- **BCrypt password hashing** - Passwords are never stored in plain text
- **Strong password requirements** - 8+ chars with uppercase, lowercase, digit, and special character
- **Short-lived access tokens** - Even if stolen, they expire fast
- **HttpOnly cookies** - JavaScript can't steal refresh tokens
- **Token rotation** - Every time you refresh, you get a new refresh token
- **Token type checking** - Can't use a refresh token as an access token
- **User validation** - Checks if user still exists when validating tokens
- **Method-level security** - Use `@PreAuthorize` for fine-grained access control

It's actually pretty secure. I'd use this in a real project (with some tweaks for production).

## Before You Deploy

Don't just deploy this as-is. Do these things first:

1. **Change the database mode** - Switch `spring.jpa.hibernate.ddl-auto=update` to `validate` or use Flyway for migrations

2. **Generate a real JWT secret:**
```bash
# On Windows PowerShell
$env:JWT_SECRET_KEY = [Convert]::ToBase64String((1..64 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))

# On Linux/Mac
export JWT_SECRET_KEY=$(openssl rand -base64 64)
```

3. **Enable secure cookies** - In AuthController.java, change `cookie.setSecure(false)` to `cookie.setSecure(true)`. This only works with HTTPS though.

4. **Update CORS** - Change from localhost to your actual domain

5. **Add rate limiting** - People will try to brute force your login endpoint. Add rate limiting so they can't spam it.

6. **Set up HTTPS** - You need SSL for production

7. **Maybe write some tests** - I know, I know, but it's a good idea

## Why This Exists

Every project needs authentication. And every time I need it, I spend hours rebuilding the same thing. Login endpoint, register endpoint, JWT tokens, refresh logic, error handling... it's always exactly the same.

So I finally decided to just save it. Now when I start a new project, I copy this folder, update the package names, and I'm done in 10 minutes instead of spending all day on it.

If you're reading this, feel free to use it. Just remember to change the JWT secret and fix those production settings before deploying.

## Questions?

The code is pretty well commented. If something doesn't make sense, just read through the files. The logic is straightforward:

- `IAuthService` defines the authentication contract
- `AuthService` implements the business logic
- `JwtService` creates and validates tokens
- `JwtAuthFilter` checks tokens on every request
- `AuthController` handles the endpoints
- `SecurityConfig` ties it all together (with `@EnableMethodSecurity`)

That's it. Nothing fancy, just solid authentication that works.

## What's New in Version 2.0

**August 2026 Update:**
- Added `@EnableMethodSecurity` for method-level security
- Strengthened password validation (8+ chars, uppercase, lowercase, digit, special char)
- Created `IAuthService` interface for better architecture
- Added `@Override` annotations to all interface methods
- Added `validateToken()` method for frontend token verification
- Fixed variable naming conventions

See `CHANGELOG.md` for detailed migration guide.

---

Built this for my banking API project. Saved it because I know I'll need it again.  
Updated August 2026 with enterprise standards.
