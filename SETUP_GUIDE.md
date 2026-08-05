# Quick Setup Guide

This should take about 5 minutes if you've done it before, maybe 10-15 if it's your first time.

## Step 1: Copy Everything

Just drag all the folders into your project. They should go in:
```
your-project/src/main/java/com/yourcompany/yourproject/
```

You'll end up with:
- config/
- controller/
- dto/
- exception/
- repository/
- security/
- service/

## Step 2: Fix Package Names

Open your IDE and do a find-and-replace across all the files you just copied:

**Find:** `com.BANK.bankapi`  
**Replace:** `com.yourcompany.yourproject` (or whatever your package is)

Make sure you select "in directory" and point it to where you copied the files.

## Step 3: Add Dependencies

Add these to your `build.gradle`:
```gradle
implementation 'org.springframework.boot:spring-boot-starter-security'
implementation 'io.jsonwebtoken:jjwt-api:0.12.5'
runtimeOnly 'io.jsonwebtoken:jjwt-impl:0.12.6'
runtimeOnly 'io.jsonwebtoken:jjwt-jackson:0.12.5'
```

Or if you're using Maven (`pom.xml`):
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.6</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
```

## Step 4: Configure application.properties

Add this to your `application.properties`:
```properties
# JWT Configuration
jwt.secret.key=${JWT_SECRET_KEY:404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970}
jwt.access.token.expiration=900000
jwt.refresh.token.expiration=604800000
```

That default secret is fine for development. Just make sure you change it for production (more on that later).

## Step 5: Update CORS

Open `AuthController.java` and change the CORS origin to match your frontend:
```java
@CrossOrigin(origins = "http://localhost:3000", allowCredentials = "true")
```

If you're using React with Vite, it's probably port 5173. If you're using Next.js, it's probably 3000. Change it to whatever yours is.

## Step 6: Rename Stuff (Optional)

The template uses "Customer" because it came from a banking project. If you want to change it to "User":

1. Rename `CustomerRepository.java` to `UserRepository.java`
2. Find and replace `Customer` with `User` in AuthService.java
3. Update your entity class name

Or just keep it as Customer. It works either way.

## Step 7: Test It

Start your app and try these:

**Register a user:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@test.com",
    "password": "Test123",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "0712345678",
    "nationalId": "12345678",
    "gender": "MALE",
    "accountType": "SAVINGS"
  }'
```

**Login:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "test@test.com",
    "password": "Test123"
  }'
```

You should get back a response with an access token. Copy that token.

**Test protected endpoint:**
```bash
curl http://localhost:8080/api/some-protected-endpoint \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

If you get a response instead of a 401 error, it's working.

## What You Get

These endpoints are now available:
- `POST /api/auth/register` - Sign up a new user
- `POST /api/auth/login` - Login
- `POST /api/auth/refresh-token` - Get new access token when it expires
- `POST /api/auth/logout` - Logout (clears refresh cookie)
- `GET /api/auth/verify` - Check if token is still valid

## Customize It

The register endpoint has a lot of fields (phone, nationalId, gender, accountType, maturityPeriodMonths) because it came from a banking app. You probably don't need all those.

**To simplify:**

1. Open `RegisterRequestDto.java` and remove fields you don't need
2. Open `AuthService.java` and update the register method
3. Update your User entity to match

Minimum fields you need:
- email
- password
- firstName
- lastName

Everything else is optional and depends on your app.

## Troubleshooting

**"Cannot resolve symbol 'Customer'"**  
You need to create a Customer entity (or rename it to User). Make sure it has:
- email field (unique)
- password field
- Other fields matching your RegisterRequestDto

**"CORS error"**  
Make sure the origin in `@CrossOrigin` matches your frontend URL exactly.

**"401 Unauthorized"**  
Check that you're sending the token in the header: `Authorization: Bearer YOUR_TOKEN`

**"JWT secret is too short"**  
The default secret in the template is long enough. If you changed it, make sure it's at least 256 bits (32 characters).

## Production Setup

Before deploying, do these things:

1. **Generate a real JWT secret:**
```bash
# Windows PowerShell
$env:JWT_SECRET_KEY = [Convert]::ToBase64String((1..64 | ForEach-Object { Get-Random -Minimum 0 -Maximum 256 }))

# Linux/Mac
export JWT_SECRET_KEY=$(openssl rand -base64 64)
```

2. **Update cookie security** in AuthController.java:
```java
cookie.setSecure(true);  // Change from false to true
```

3. **Change CORS** to your actual domain instead of localhost

4. **Update database config:**
```properties
spring.jpa.hibernate.ddl-auto=validate  # Not "update" or "create-drop"
```

5. **Set up HTTPS** - The secure cookies only work with HTTPS

That's it. You should be good to go.
