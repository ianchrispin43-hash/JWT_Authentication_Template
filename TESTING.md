# Testing Your Authentication

Once you've set everything up, here's how to test it actually works.

## Using curl (Command Line)

### 1. Register a User

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "Test123",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "0712345678",
    "nationalId": "12345678",
    "gender": "MALE",
    "accountType": "SAVINGS"
  }'
```

If it works, you'll get back something like:
```json
{
  "message": "Customer registered successfully!",
  "userId": 1,
  "fullName": "John Doe",
  "email": "test@example.com",
  "gender": "MALE",
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "test@example.com",
    "password": "Test123"
  }'
```

Same response as register. Copy that access token.

### 3. Verify Token

```bash
curl http://localhost:8080/api/auth/verify \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

Replace YOUR_ACCESS_TOKEN_HERE with the token you got from login.

Should return:
```json
{
  "valid": true,
  "user": {
    "email": "test@example.com",
    "userId": 1,
    "fullName": "John Doe"
  }
}
```

### 4. Test Protected Endpoint

If you have other protected endpoints, test them:
```bash
curl http://localhost:8080/api/your-endpoint \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN_HERE"
```

Should work. If you get 401 or 403, something's wrong with the token.

### 5. Logout

```bash
curl -X POST http://localhost:8080/api/auth/logout
```

This clears the refresh token cookie.

## Using Postman

### Setup

1. Open Postman
2. Create a new collection called "Auth Tests"
3. Add these requests:

### Register Request

- Method: POST
- URL: http://localhost:8080/api/auth/register
- Headers: Content-Type: application/json
- Body (raw JSON):
```json
{
  "email": "test@example.com",
  "password": "Test123",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "0712345678",
  "nationalId": "12345678",
  "gender": "MALE",
  "accountType": "SAVINGS"
}
```

### Login Request

- Method: POST
- URL: http://localhost:8080/api/auth/login
- Headers: Content-Type: application/json
- Body (raw JSON):
```json
{
  "identifier": "test@example.com",
  "password": "Test123"
}
```

After you login, copy the accessToken from the response.

### Verify Request

- Method: GET
- URL: http://localhost:8080/api/auth/verify
- Headers:
  - Authorization: Bearer YOUR_TOKEN_HERE
  
Replace YOUR_TOKEN_HERE with the token you copied.

### Using Collection Variables

To make this easier, you can save the token automatically:

1. In the login request, go to the "Tests" tab
2. Add this script:
```javascript
var jsonData = pm.response.json();
pm.collectionVariables.set("accessToken", jsonData.accessToken);
```

3. In other requests, use this in the Authorization header:
```
Bearer {{accessToken}}
```

Now the token gets saved automatically when you login.

## Testing Token Expiration

Access tokens expire after 15 minutes. To test this:

1. Login and get a token
2. Wait 16 minutes (or change the expiration time in application.properties)
3. Try to verify the token
4. Should get: `{"valid": false, "error": "Invalid or expired token"}`

To test faster, temporarily change application.properties:
```properties
jwt.access.token.expiration=60000  # 1 minute instead of 15
```

## Testing Refresh Token

The refresh token is stored in an HttpOnly cookie. Testing this is tricky with curl.

In Postman:
1. Login (refresh token cookie gets set automatically)
2. Wait for access token to expire
3. Call POST http://localhost:8080/api/auth/refresh-token
4. Should get a new access token

## Common Issues

**"401 Unauthorized" on protected endpoints**
- Check that you're sending the Authorization header
- Make sure it's "Bearer TOKEN" not just "TOKEN"
- Verify the token hasn't expired (15 min limit)

**"403 Forbidden"**
- Token is invalid or tampered with
- Try logging in again to get a fresh token

**"Duplicate email" error on register**
- That email is already in the database
- Try a different email or clear your database

**"Invalid credentials" on login**
- Wrong password or user doesn't exist
- Check that you registered the user first
- Passwords are case-sensitive

**CORS errors in browser**
- Update the @CrossOrigin in AuthController.java
- Make sure the origin matches your frontend URL exactly

## What to Test

Basic flow:
1. Register a user
2. Login with that user
3. Verify the token works
4. Access a protected endpoint
5. Wait for token to expire
6. Try to access endpoint again (should fail)
7. Refresh the token
8. Access endpoint again (should work)
9. Logout

If all of that works, your auth system is good.

## Frontend Testing

If you're testing from a React/Vue/Angular app:

```javascript
// Register
const response = await fetch('http://localhost:8080/api/auth/register', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    email: 'test@example.com',
    password: 'Test123',
    firstName: 'John',
    lastName: 'Doe',
    phone: '0712345678',
    nationalId: '12345678',
    gender: 'MALE',
    accountType: 'SAVINGS'
  })
});

const data = await response.json();
localStorage.setItem('accessToken', data.accessToken);

// Use token
const protectedResponse = await fetch('http://localhost:8080/api/your-endpoint', {
  headers: {
    'Authorization': `Bearer ${localStorage.getItem('accessToken')}`
  },
  credentials: 'include' // Important for cookies
});
```

Make sure to use `credentials: 'include'` so the refresh token cookie gets sent.

## Database Checks

If something's not working, check the database:

```sql
-- See registered users
SELECT id, email, first_name, last_name FROM customer;

-- Check password is hashed
SELECT email, password FROM customer;
-- Password should be a long hash starting with $2a$ or $2b$
-- If you see plain text, BCrypt isn't working
```

That should cover most testing scenarios. If something doesn't work, check the logs. Spring Boot will tell you what's wrong.
