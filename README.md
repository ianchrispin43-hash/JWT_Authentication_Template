# JWT Authentication Template

The auth code I pulled out of my [bankapi](https://github.com/ianchrispin43-hash/bankapi) project so I don't have to rewrite login and token refresh every time.

It's Spring Boot + Spring Security with JWTs. Copy the folders in, rename the package, and you have register, login, refresh and logout.

## What's in it

- Register / login / logout / verify endpoints
- Access token (15 min) returned in the body, refresh token (7 days) in an HttpOnly cookie
- Refresh token rotation: every refresh issues a new refresh token
- Token type claim, so a refresh token can't be used as an access token
- BCrypt passwords, min 8 chars with upper, lower, digit and symbol
- `@EnableMethodSecurity` so you can use `@PreAuthorize`
- Global exception handler

## Files

```
security/   JwtService (create/validate tokens), JwtAuthFilter (runs per request)
config/     SecurityConfig, PasswordEncoderConfig
controller/ AuthController
service/    IAuthService, AuthService
dto/        LoginRequestDto, RegisterRequestDto, AuthResponseDto
util/       AuthenticationHelper, CookieUtil, JwtTokenExtractor
exception/  GlobalExceptionHandler + custom exceptions
repository/ CustomerRepository
```

The user entity is called `Customer` because it came from a banking app. Rename it to `User` if you want.

## Using it

1. Copy the folders into `src/main/java/<your package>/` and replace `com.BANK.bankapi` with your package name.
2. Add the dependencies:

```gradle
implementation 'org.springframework.boot:spring-boot-starter-security'
implementation 'io.jsonwebtoken:jjwt-api:0.12.5'
runtimeOnly 'io.jsonwebtoken:jjwt-impl:0.12.5'
runtimeOnly 'io.jsonwebtoken:jjwt-jackson:0.12.5'
```

3. Add to `application.properties`:

```properties
jwt.secret.key=${JWT_SECRET_KEY}
jwt.access.token.expiration=900000
jwt.refresh.token.expiration=604800000
```

4. `RegisterRequestDto` still has banking fields (national ID, account type). Remove what you don't need and update `AuthService` to match.
5. Change the CORS origin in `AuthController` from `http://localhost:5173` to your frontend.

## Endpoints

```
POST /api/auth/register
POST /api/auth/login
POST /api/auth/refresh-token
POST /api/auth/logout
GET  /api/auth/verify
```

## Before using it for real

- Generate a proper secret: `openssl rand -base64 64`
- Set `cookie.setSecure(true)` (needs HTTPS)
- Use `ddl-auto=validate` or Flyway instead of `update`
- Add rate limiting on `/login`
- Write tests

For newer projects I've moved to Keycloak instead of handling JWTs myself, see [spring-bff-gateway-template](https://github.com/ianchrispin43-hash/spring-bff-gateway-template).
