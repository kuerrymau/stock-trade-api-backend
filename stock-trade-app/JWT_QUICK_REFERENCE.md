# JWT Quick Reference Card

## 🔑 Get Started in 3 Steps

### Step 1: Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'
```

**Response:**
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

### Step 2: Copy Access Token
```
TOKEN="eyJhbGciOiJIUzUxMiJ9..."
```

### Step 3: Use in API Calls
```bash
curl -X GET http://localhost:8080/api/v1/trades \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🛠️ Common Operations

### Get All Trades
```bash
curl -X GET http://localhost:8080/api/v1/trades \
  -H "Authorization: Bearer $TOKEN"
```

### Create a Trade
```bash
curl -X POST http://localhost:8080/api/v1/trades \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "user": {"userId":"user1","username":"admin","email":"admin@example.com"},
    "symbol": "AAPL",
    "quantity": 100,
    "price": 150.50,
    "tradeType": "BUY"
  }'
```

### Get Trade by ID
```bash
curl -X GET http://localhost:8080/api/v1/trades/1 \
  -H "Authorization: Bearer $TOKEN"
```

### Update Trade
```bash
curl -X PUT http://localhost:8080/api/v1/trades/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "user": {"userId":"user1","username":"admin","email":"admin@example.com"},
    "symbol": "AAPL",
    "quantity": 150,
    "price": 160.00,
    "tradeType": "BUY"
  }'
```

### Delete Trade
```bash
curl -X DELETE http://localhost:8080/api/v1/trades/1 \
  -H "Authorization: Bearer $TOKEN"
```

### Get User Portfolio
```bash
curl -X GET http://localhost:8080/api/v1/users/user1/portfolio \
  -H "Authorization: Bearer $TOKEN"
```

### Refresh Token
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Authorization: Bearer $REFRESH_TOKEN"
```

---

## 🔐 Demo Credentials

```
Username: admin    | Password: admin123  | Roles: ADMIN, USER
Username: trader   | Password: trader123 | Roles: USER
Username: user     | Password: user123   | Roles: USER
```

---

## 📊 Using Postman

1. **Login Request**
   - Method: POST
   - URL: `http://localhost:8080/api/v1/auth/login`
   - Headers: `Content-Type: application/json`
   - Body:
     ```json
     {
       "username": "admin",
       "password": "admin123"
     }
     ```

2. **Copy Access Token from Response**

3. **Set Authorization for All Requests**
   - Go to "Authorization" tab
   - Type: "Bearer Token"
   - Token: `<paste-your-access-token>`

4. **Make Authenticated Requests**
   - All requests now include the JWT token automatically

---

## 📖 Using Swagger UI

1. Go to: http://localhost:8080/swagger-ui.html
2. Click "Authorize" button (top right)
3. Paste your JWT token (without "Bearer " prefix)
4. Click "Authorize"
5. All endpoints now include your token
6. Use the "Try it out" button to test

---

## ⏰ Token Expiration

- **Access Token**: Expires in 1 hour (3600000ms)
- **Refresh Token**: Expires in 24 hours (86400000ms)

### What to Do When Access Token Expires

1. **Use Refresh Token:**
   ```bash
   curl -X POST http://localhost:8080/api/v1/auth/refresh \
     -H "Authorization: Bearer $REFRESH_TOKEN"
   ```

2. **Get New Access Token from Response**

3. **Continue Using New Token**

---

## 🚨 Common Errors

| Error | Solution |
|-------|----------|
| 401 Unauthorized | Token missing or invalid |
| 403 Forbidden | Token expired |
| 400 Bad Request | Wrong request format |
| 405 Method Not Allowed | Wrong HTTP method |

---

## 💡 Pro Tips

### Save Token to File
```bash
# Save token
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r '.access_token')

echo $TOKEN > token.txt
```

### Load Token from File
```bash
TOKEN=$(cat token.txt)
curl -X GET http://localhost:8080/api/v1/trades \
  -H "Authorization: Bearer $(cat token.txt)"
```

### Use Environment Variable
```bash
export JWT_TOKEN="your-token-here"
curl -X GET http://localhost:8080/api/v1/trades \
  -H "Authorization: Bearer $JWT_TOKEN"
```

### Decode Token (Linux/Mac - requires jq)
```bash
echo $TOKEN | cut -d '.' -f2 | base64 -d | jq '.'
```

---

## 🔗 Useful Links

- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/v3/api-docs
- H2 Database: http://localhost:8080/h2-console
- JWT Decoder: https://jwt.io

---

## 📌 Remember

✅ Always include `Authorization: Bearer <token>` header
✅ Check token hasn't expired
✅ Use Bearer token, not Basic Auth
✅ Keep token secure (don't share)
✅ Use HTTPS in production
✅ Refresh token when needed
