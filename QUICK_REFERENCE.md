# Quick Reference

Stuff you'll probably forget and need to look up later.

## API Endpoints

```
POST   /api/auth/register        Register new user
POST   /api/auth/login           Login
POST   /api/auth/refresh-token   Get new access token
POST   /api/auth/logout          Clear refresh cookie
GET    /api/auth/verify          Check if token is valid
```

## Token Expiration Times

Access Token: 15 minutes  
Refresh Token: 7 days

Change in application.properties:
```properties
jwt.access.token.expiration=900000        # milliseconds (15 min)
jwt.refresh.token.expiration=604800000    # milliseconds (7 days)
```

## Using Tokens in Requests

```bash
# With curl
curl http://localhost:8080/api/endpoint \
  -H "Authorization: Bearer YOUR_TOKEN"

# In JavaScript
fetch('http://localhost:8080/api/endpoint', {
  headers: {
    'Authorization': `Bearer ${token}`
  },
  credentials: 'include'  // For refresh token cookie
})
```

## Generate New JWT Secret

```bash
# Windows PowerShell
$env:JWT_SECRET_KEY = [Convert]::ToBase64String((1..64 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))

# Linux/Mac
export JWT_SECRET_KEY=$(openssl rand -base64 64)
```

## CORS Configuration

In AuthController.java:
```java
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
```

Change the origin to match your frontend.

Common ports:
- React (Vite): 5173
- React (CRA): 3000
- Next.js: 3000
- Vue: 5173
- Angular: 4200

## Common Errors

**"Cannot resolve symbol 'Customer'"**  
You need a Customer entity (or User entity). Make sure it has email and password fields.

**"401 Unauthorized"**  
Token is missing, expired, or invalid. Login again.

**"403 Forbidden"**  
Token signature is invalid. Someone tampered with it.

**CORS error**  
@CrossOrigin URL doesn't match your frontend exactly.

**"JWT secret too short"**  
Your secret needs to be at least 256 bits (32 characters). Use the default or generate a new one.

## Files You'll Edit Most

1. `RegisterRequestDto.java` - Add/remove fields
2. `AuthService.java` - Change registration logic
3. `AuthController.java` - Update CORS
4. `application.properties` - Configure secrets and expiration

## Files You Won't Touch

1. `JwtService.java` - Just works
2. `JwtAuthFilter.java` - Don't need to change
3. `SecurityConfig.java` - Maybe add public endpoints
4. `PasswordEncoderConfig.java` - Leave it alone

## Package Name Changes

Find and replace in all files:
```
com.BANK.bankapi → com.yourcompany.yourproject
```

## Renaming Customer to User

Files to change:
1. `CustomerRepository.java` → `UserRepository.java`
2. In `AuthService.java`: Customer → User
3. Your entity class name

## Production Checklist

Before deploying:
- [ ] Change JWT secret to unique value
- [ ] Set `cookie.setSecure(true)` in AuthController
- [ ] Update CORS to production domain
- [ ] Change `spring.jpa.hibernate.ddl-auto` to validate
- [ ] Enable HTTPS
- [ ] Add rate limiting
- [ ] Test everything

## Testing Commands

Register:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"Test123","firstName":"John","lastName":"Doe","phone":"0712345678","nationalId":"12345678","gender":"MALE","accountType":"SAVINGS"}'
```

Login:
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"test@test.com","password":"Test123"}'
```

Verify:
```bash
curl http://localhost:8080/api/auth/verify \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## Config Files

**build.gradle** - Add JWT dependencies  
**application.properties** - Configure JWT secret and expiration  
**AuthController.java** - Update CORS

## Security Features

- BCrypt password hashing
- Short-lived access tokens (15 min)
- Long-lived refresh tokens (7 days)
- HttpOnly cookies (XSS protection)
- Token rotation (new refresh token on each use)
- Token type validation (can't misuse refresh token)

## How the Flow Works

```
1. User registers → Password hashed → Saved to DB
2. User logs in → Password checked → Tokens generated
3. Access token in response, refresh token in cookie
4. User uses access token for API calls
5. After 15 min, access token expires
6. User calls /refresh-token → Gets new access token
7. User logs out → Refresh cookie cleared
```

## Useful SQL Queries

```sql
-- View all users
SELECT * FROM customer;

-- Check if password is hashed
SELECT email, password FROM customer;
-- Should see $2a$ or $2b$ prefix

-- Delete all users (for testing)
DELETE FROM customer;
```

## JWT Token Structure

A JWT looks like this:
```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ0ZXN0QHRlc3QuY29tIiwidHlwZSI6ImFjY2VzcyIsImlhdCI6MTcwMDAwMDAwMCwiZXhwIjoxNzAwMDAwOTAwfQ.signature
```

Three parts separated by dots:
1. Header (algorithm and type)
2. Payload (email, expiration, token type)
3. Signature (verifies it's legit)

You can decode it at jwt.io but don't paste real tokens there (it's public).

## Frontend Integration

Save token:
```javascript
localStorage.setItem('accessToken', data.accessToken);
```

Use token:
```javascript
const token = localStorage.getItem('accessToken');
fetch(url, {
  headers: { 'Authorization': `Bearer ${token}` },
  credentials: 'include'
});
```

Verify on load:
```javascript
const response = await fetch('/api/auth/verify', {
  headers: { 'Authorization': `Bearer ${token}` }
});
const data = await response.json();
if (!data.valid) {
  localStorage.removeItem('accessToken');
  // redirect to login
}
```

## That's It

Everything else is in the detailed docs. This is just the stuff you'll need to reference quickly.
