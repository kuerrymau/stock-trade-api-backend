# JWT Authentication Implementation Guide

## Overview
This project now implements **JWT (JSON Web Token)** authentication following industry best practices. All REST API endpoints (except login and health check) are now protected by JWT Bearer token authentication.

## Key Features Implemented

### 1. **JWT Authentication**
- Bearer token-based stateless authentication
- Uses JJWT library with HS512 signing algorithm
- Token expiration and refresh token mechanism
- Role-based access control (RBAC)

### 2. **Security Best Practices**
- ✅ Secure key management with environment-based configuration
- ✅ Token expiration (1 hour for access token, 24 hours for refresh token)
- ✅ Refresh token mechanism for long-lived sessions
- ✅ Role-based claims in JWT payload
- ✅ Stateless session management
- ✅ Security headers (X-XSS-Protection, Content-Security-Policy, etc.)
- ✅ BCrypt password hashing
- ✅ HTTPS-ready configuration (HttpOnly cookies enabled)
- ✅ Comprehensive error handling and logging

### 3. **Endpoints**

#### Authentication Endpoints (Public)
```
POST   /api/v1/auth/login        - Login and get JWT tokens
POST   /api/v1/auth/refresh      - Refresh access token
```

#### Protected Endpoints
All other endpoints at `/api/v1/trades/**`, `/api/v1/stocks/**`, `/api/v1/users/**` require JWT authentication.

#### Health Check (Public)
```
GET    /api/v1/health            - Health check endpoint
```

---

## Getting Started

### 1. **Get an Access Token**

#### Using cURL:
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

#### Response:
```json
{
  "access_token": "eyJhbGciOiJIUzUxMiJ9...",
  "refresh_token": "eyJhbGciOiJIUzUxMiJ9...",
  "token_type": "Bearer",
  "username": "admin",
  "roles": ["ADMIN", "USER"],
  "expires_in": 3600000
}
```

### 2. **Use the Token in Requests**

#### Using cURL:
```bash
curl -X GET http://localhost:8080/api/v1/trades \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

#### Using Swagger UI:
1. Navigate to http://localhost:8080/swagger-ui.html
2. Click the "Authorize" button (top right)
3. Paste your JWT token (without "Bearer " prefix)
4. Click "Authorize" and start testing endpoints

### 3. **Refresh an Expired Token**

When your access token expires, use the refresh token to get a new one:

```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Authorization: Bearer eyJhbGciOiJIUzUxMiJ9..."
```

---

## Demo Users

The application comes with these pre-configured users for testing:

| Username | Password | Roles |
|----------|----------|-------|
| admin    | admin123 | ADMIN, USER |
| trader   | trader123| USER |
| user     | user123  | USER |

---

## JWT Token Structure

The JWT token consists of three parts separated by dots: `header.payload.signature`

### Header
```json
{
  "alg": "HS512",
  "typ": "JWT"
}
```

### Payload (Claims)
```json
{
  "sub": "admin",           // Subject (username)
  "roles": ["ADMIN", "USER"], // User roles
  "iat": 1707043200,       // Issued at
  "exp": 1707046800       // Expiration time
}
```

### Signature
```
HMACSHA512(base64UrlEncode(header) + "." + base64UrlEncode(payload), secret)
```

---

## Configuration

### JWT Properties (in `application.properties`)

```properties
# JWT secret key (CHANGE IN PRODUCTION!)
jwt.secret-key=aW15LXN1cGVyLXNlY3JldC1rZXktdGhhdC1zaG91bGQtYmUtYXQtbGVhc3QtODgtY2hhcmFjdGVycy1mb3ItaHM1MTItYW5kLWNoYW5nZWQtaW4tcHJvZHVjdGlvbg==

# Access token expiration: 1 hour (3600000 ms)
jwt.expiration=3600000

# Refresh token expiration: 24 hours (86400000 ms)
jwt.refresh-expiration=86400000
```

### How to Generate a Secure Secret Key

#### Linux/Mac:
```bash
echo $RANDOM | md5sum | base64
```

#### PowerShell (Windows):
```powershell
[Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes((New-Guid).ToString()))
```

#### Online Generator:
Visit https://www.allkeysgenerator.com/Random-Base64-Generator.html and generate at least 88 characters.

---

## Architecture

### Components

1. **JwtUtil.java** - Token generation and validation
2. **JwtAuthenticationFilter.java** - Request filter for JWT validation
3. **AuthController.java** - Login and token refresh endpoints
4. **SecurityConfig.java** - Spring Security configuration with JWT
5. **AuthRequest/AuthResponse DTOs** - Request/response models

### Flow Diagram

```
Client Request
    ↓
JwtAuthenticationFilter
    ↓
Extract Bearer Token from Authorization Header
    ↓
Validate Token with JwtUtil
    ↓
Extract Username and Roles
    ↓
Set Spring Security Context
    ↓
Route to Controller
    ↓
Process Request
    ↓
Return Response
```

---

## Production Checklist

### Security Hardening
- [ ] **Change JWT Secret Key** - Use a strong, random, environment-specific secret
- [ ] **Enable HTTPS** - Set `server.ssl.enabled=true` and configure certificates
- [ ] **Update Token Expiration** - Adjust based on security requirements
- [ ] **Database-backed Users** - Replace in-memory UserDetailsService with database authentication
- [ ] **Add Rate Limiting** - Implement request throttling for login endpoint
- [ ] **Implement Audit Logging** - Log all authentication attempts
- [ ] **Add IP Whitelisting** - Restrict API access to known IPs
- [ ] **Enable CORS Properly** - Configure CORS for your frontend domain

### Configuration

1. **application-prod.properties** (Create for production):
```properties
# Use environment variables
jwt.secret-key=${JWT_SECRET_KEY}
jwt.expiration=${JWT_EXPIRATION:3600000}
jwt.refresh-expiration=${JWT_REFRESH_EXPIRATION:86400000}

# Disable debug logging
logging.level.root=WARN
logging.level.com.backendapi.stocktradeapp=INFO

# Disable H2 console
spring.h2.console.enabled=false
```

2. **Run with production profile**:
```bash
java -jar app.jar --spring.profiles.active=prod
```

### Environment Variables
```bash
export JWT_SECRET_KEY="your-secure-base64-encoded-key-here"
export JWT_EXPIRATION=3600000
export JWT_REFRESH_EXPIRATION=86400000
```

---

## Error Handling

### Common Errors and Solutions

| Error | Cause | Solution |
|-------|-------|----------|
| 401 Unauthorized | Missing/Invalid token | Ensure token is in `Authorization: Bearer <token>` |
| 403 Forbidden | Token expired | Use refresh endpoint to get new token |
| 400 Bad Request | Invalid request format | Check request body and headers |
| 500 Internal Error | Server error | Check application logs |

---

## Testing

### Using Postman

1. **Login Request**:
   - POST `http://localhost:8080/api/v1/auth/login`
   - Body (raw JSON):
   ```json
   {
     "username": "admin",
     "password": "admin123"
   }
   ```
   - Copy the `access_token` from response

2. **Use Token in Requests**:
   - Go to "Authorization" tab
   - Type: "Bearer Token"
   - Token: Paste your access_token
   - Now make requests to protected endpoints

### Using curl

```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r '.access_token')

# Use token in request
curl -X GET http://localhost:8080/api/v1/trades \
  -H "Authorization: Bearer $TOKEN"
```

---

## Troubleshooting

### Token Not Working
1. Check token hasn't expired (`expires_in` field)
2. Verify exact format: `Authorization: Bearer <token>`
3. Check Bearer prefix (case-sensitive)
4. Regenerate token by logging in again

### SecurityConfig Issues
- Ensure `JwtAuthenticationFilter` is injected
- Check that filter is added before `UsernamePasswordAuthenticationFilter`
- Verify `AuthenticationManager` bean is present

### JJWT Dependency Issues
- Ensure all three JJWT artifacts are in pom.xml (api, impl, jackson)
- Clear Maven cache: `mvn clean`
- Rebuild: `mvn install`

---

## Future Enhancements

1. **Token Blacklisting** - Implement logout with token invalidation
2. **Two-Factor Authentication (2FA)** - Add OTP support
3. **OAuth2 Integration** - Support social login (Google, GitHub)
4. **Redis Caching** - Cache token validation results
5. **Audit Trail** - Log all authentication events
6. **Bot Protection** - Implement CAPTCHA on login
7. **Device Tracking** - Track devices and sessions

---

## References

- [JJWT GitHub](https://github.com/jwtk/jjwt)
- [JWT Best Practices (IANA)](https://tools.ietf.org/html/rfc8949)
- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [OWASP JWT Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/JSON_Web_Token_for_Java_Cheat_Sheet.html)

---

## Support

For issues or questions:
1. Check the troubleshooting section above
2. Review application logs: `tail -f app.log`
3. Check Spring Security debug logs: `logging.level.org.springframework.security=DEBUG`
4. Verify JWT configuration in `application.properties`
