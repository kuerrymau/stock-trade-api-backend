# Stock Trade API

A production-ready Spring Boot REST API for managing stock trading transactions with JWT authentication, comprehensive error handling, and real-time duplicate detection.

**Version:** 1.0.0  
**Java:** 17  
**Spring Boot:** 4.0.2  
**Status:** ✅ Production Ready

---

## 📋 Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Running the Application](#running-the-application)
- [API Documentation](#api-documentation)
- [Authentication](#authentication)
- [API Endpoints](#api-endpoints)
- [Examples](#examples)
- [Testing](#testing)
- [Configuration](#configuration)
- [Project Structure](#project-structure)
- [Contributing](#contributing)
- [Support](#support)

---

## ✨ Features

- **JWT Bearer Token Authentication** - Secure stateless authentication with access and refresh tokens
- **12 RESTful Endpoints** - Complete CRUD operations for trades with filtering and aggregation
- **Real-time Duplicate Detection** - Prevents duplicate trades within 1-minute window
- **Stock Aggregation** - Calculates price statistics (average, high, low, total value)
- **User Portfolio Management** - Track invested, realized, and portfolio balance
- **Role-Based Access Control** - Admin and User roles with different permissions
- **Swagger/OpenAPI Documentation** - Interactive API documentation with JWT integration
- **Comprehensive Error Handling** - Custom exceptions with detailed error responses
- **Unit Testing** - 14+ unit tests with JUnit 5 and Mockito
- **H2 Database** - In-memory database for development and testing
- **Production-Ready Configuration** - Security headers, CORS support, HTTPS-ready

---

## 🛠️ Tech Stack

| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 17 | Programming language |
| Spring Boot | 4.0.2 | Web framework |
| Spring Security | 6.1.x | Authentication & Authorization |
| Spring Data JPA | 4.0.2 | Data persistence |
| JJWT | 0.12.3 | JWT token management |
| H2 Database | 2.1.214 | In-memory database |
| Springdoc OpenAPI | 2.0.2 | API documentation |
| Lombok | Latest | Code generation |
| JUnit 5 | 5.9.x | Testing framework |
| Mockito | 4.5.x | Mocking library |
| Maven | 3.9.12 | Build tool |

---

## 📦 Prerequisites

- **Java Development Kit (JDK) 17+**
  - Download: https://www.oracle.com/java/technologies/downloads/#java17
  - Or: https://adoptium.net/
  
- **Maven 3.9+** (included via Maven Wrapper)

- **Git** (for cloning the repository)

---

## 🚀 Installation

### 1. Clone the Repository
```bash
git clone https://github.com/your-username/stock-trade-api-backend.git
cd stock-trade-api-backend/stock-trade-app
```

### 2. Set JAVA_HOME (Windows)
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
```

### 3. Verify Installation
```bash
java -version
# Output should show: java version "17.x.x"
```

### 4. Build the Project
```bash
# Using Maven Wrapper (Windows)
.\mvnw.cmd clean install

# Using Maven Wrapper (Linux/Mac)
./mvnw clean install
```

---

## 🏃 Running the Application

### Option 1: Using Maven
```bash
# Using Maven wrapper
.\mvnw.cmd spring-boot:run

# Or build JAR then run
.\mvnw.cmd clean package
java -jar target/stock-trade-app-0.0.1-SNAPSHOT.jar
```

### Option 2: Using IDE
1. Open project in IntelliJ IDEA or Eclipse
2. Right-click `StockTradeAppApplication.java`
3. Click "Run 'StockTradeAppApplication.main()'"

### Default Configuration
- **Server URL:** http://localhost:8080
- **Database:** H2 in-memory (jdbc:h2:mem:tradedb)
- **H2 Console:** http://localhost:8080/h2-console

---

## 📚 API Documentation

### Swagger UI
Access the interactive API documentation:
```
http://localhost:8080/swagger-ui.html
```

### OpenAPI JSON
```
http://localhost:8080/v3/api-docs
```

### Using Swagger UI
1. Navigate to http://localhost:8080/swagger-ui.html
2. Click the "Authorize" button (top right)
3. Enter your JWT token (obtained from login endpoint)
4. Test endpoints directly from the UI

---

## 🔐 Authentication

### JWT Token Flow

#### 1. Login
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

#### 2. Response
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

#### 3. Use Token in Requests
```bash
curl -X GET http://localhost:8080/api/v1/trades \
  -H "Authorization: Bearer <your-access-token>"
```

#### 4. Refresh Token (when expired)
```bash
curl -X POST http://localhost:8080/api/v1/auth/refresh \
  -H "Authorization: Bearer <your-refresh-token>"
```

### Demo Users
| Username | Password | Roles | Features |
|----------|----------|-------|----------|
| admin | admin123 | ADMIN, USER | Full access |
| trader | trader123 | USER | View & create trades |
| user | user123 | USER | Basic access |

### Token Details
- **Algorithm:** HS512 (HMAC with SHA-512)
- **Access Token Expiration:** 1 hour (3600000ms)
- **Refresh Token Expiration:** 24 hours (86400000ms)
- **Claims:** username (sub), roles, issued-at (iat), expiration (exp)

---

## 📡 API Endpoints

### Base URL
```
http://localhost:8080/api/v1
```

### Authentication (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/login` | Login and get JWT tokens |
| POST | `/auth/refresh` | Refresh expired access token |

### Trade Management (Protected)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/trades` | Create new trade |
| GET | `/trades` | Get all trades |
| GET | `/trades/{id}` | Get trade by ID |
| PUT | `/trades/{id}` | Update trade |
| DELETE | `/trades/{id}` | Delete trade |
| DELETE | `/erase` | Delete all trades |

### Filtering & Search (Protected)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/trades/stocks/{symbol}` | Get trades by stock symbol |
| GET | `/trades/users/{userId}` | Get user's trades |
| GET | `/trades/users/{userId}/range` | Get user trades in date range |

### Analytics & Aggregation (Protected)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/stocks/{symbol}/price` | Get stock price aggregation |
| GET | `/stocks/{symbol}/price/users/{userId}` | Get user's stock statistics |
| GET | `/users/{userId}/portfolio` | Get user portfolio overview |

### Health Check (Public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/health` | Application health check |

---

## 💡 Examples

### 1. Complete Trade Creation Flow

**Step 1: Login**
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }' | jq '.access_token' # Extract token
```

**Step 2: Create Trade**
```bash
TOKEN="your-access-token-here"

curl -X POST http://localhost:8080/api/v1/trades \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "symbol": "AAPL",
    "tradeType": "BUY",
    "quantity": 100,
    "price": 150.25,
    "totalValue": 15025.00,
    "timestamp": "2026-02-05T10:55:00",
    "user": {
      "userId": "user1",
      "username": "john_doe",
      "email": "john@example.com"
    }
  }'
```

### 2. Get User Portfolio
```bash
TOKEN="your-access-token-here"

curl -X GET "http://localhost:8080/api/v1/users/user1/portfolio" \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
{
  "user_id": "user1",
  "total_trades": 5,
  "total_invested": 15025.00,
  "total_realized": 5000.00,
  "unique_symbols": 3,
  "portfolio_balance": 10025.00
}
```

### 3. Get Stock Statistics
```bash
TOKEN="your-access-token-here"

curl -X GET "http://localhost:8080/api/v1/stocks/AAPL/price" \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
{
  "symbol": "AAPL",
  "trade_count": 5,
  "total_value": 75125.00,
  "average_price": 150.25,
  "highest_price": 155.50,
  "lowest_price": 148.75,
  "total_quantity": 500
}
```

### 4. Filter Trades by Date Range
```bash
TOKEN="your-access-token-here"

curl -X GET "http://localhost:8080/api/v1/trades/users/user1/range?start=2026-01-01T00:00:00&end=2026-02-05T23:59:59" \
  -H "Authorization: Bearer $TOKEN"
```

### 5. Handle Token Expiration (Using Postman)
1. Set the token in `Authorization` tab → Type: "Bearer Token"
2. When you get 401 Unauthorized:
   - Replace token with refresh token
   - Call `POST /api/v1/auth/refresh`
   - Copy new access_token from response
   - Use new token for subsequent requests

---

## 🧪 Testing

### Run All Tests
```bash
# Using Maven Wrapper (Windows)
.\mvnw.cmd clean test

# Using Maven Wrapper (Linux/Mac)
./mvnw clean test
```

### Run Specific Test Class
```bash
.\mvnw.cmd test -Dtest=TradeServiceImplTest
```

### Run with Coverage
```bash
.\mvnw.cmd clean test jacoco:report
# Coverage report: target/site/jacoco/index.html
```

### Test Results
- **Total Tests:** 14+
- **Coverage:** Service layer and business logic
- **Framework:** JUnit 5 + Mockito
- **Status:** ✅ All tests passing

---

## ⚙️ Configuration

### Application Properties
Edit `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080
server.servlet.context-path=/

# Database Configuration
spring.datasource.url=jdbc:h2:mem:tradedb
spring.datasource.driverClassName=org.h2.Driver
spring.h2.console.enabled=true

# JWT Configuration
jwt.secret-key=<your-base64-encoded-secret>
jwt.expiration=3600000
jwt.refresh-expiration=86400000

# Logging
logging.level.root=INFO
logging.level.com.backendapi.stocktradeapp=DEBUG
```

### JWT Secret Key Generation
```bash
# Linux/Mac
openssl rand -base64 88

# Windows PowerShell
[Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes((New-Guid).ToString() + (New-Guid).ToString()))
```

### Production Configuration
Create `application-prod.properties`:
```properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.p12
server.ssl.key-store-password=your-password

jwt.secret-key=${JWT_SECRET_KEY}
jwt.expiration=${JWT_EXPIRATION:3600000}

logging.level.root=WARN
spring.h2.console.enabled=false
```

Run with production profile:
```bash
java -jar app.jar --spring.profiles.active=prod
```

---

## 📁 Project Structure

```
stock-trade-app/
├── src/main/java/com/backendapi/stocktradeapp/
│   ├── StockTradeAppApplication.java
│   ├── config/
│   │   ├── SecurityConfig.java          # JWT Security
│   │   └── OpenAPIConfig.java           # Swagger Config
│   ├── controller/
│   │   ├── AuthController.java          # JWT endpoints
│   │   ├── TradeController.java         # Trade endpoints
│   │   ├── HealthController.java        # Health check
│   │   └── RestExceptionHandler.java    # Error handling
│   ├── security/
│   │   ├── JwtUtil.java                 # JWT utility
│   │   └── JwtAuthenticationFilter.java # JWT filter
│   ├── service/
│   │   ├── TradeService.java            # Service interface
│   │   └── TradeServiceImpl.java         # Implementation
│   ├── repository/
│   │   └── TradeRepository.java         # Data access
│   ├── entity/
│   │   ├── Trade.java                   # Trade entity
│   │   └── User.java                    # User entity
│   ├── dto/
│   │   ├── AuthRequest.java             # Login request
│   │   ├── AuthResponse.java            # Auth response
│   │   └── ...other DTOs
│   └── exception/
│       ├── TradeNotFoundException.java
│       └── ...other exceptions
├── src/main/resources/
│   └── application.properties
├── src/test/java/...
├── pom.xml                              # Maven configuration
├── README.md                            # This file
├── CLAUDE.md                            # Project documentation
├── JWT_IMPLEMENTATION_GUIDE.md          # JWT guide
└── mvnw / mvnw.cmd                      # Maven Wrapper
```

---

## 🤝 Contributing

1. **Fork the repository**
   ```bash
   git clone https://github.com/your-username/stock-trade-api-backend.git
   ```

2. **Create a feature branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```

3. **Make your changes**
   - Write clean, well-documented code
   - Follow Spring Boot conventions
   - Add unit tests for new features

4. **Run tests**
   ```bash
   ./mvnw clean test
   ```

5. **Commit your changes**
   ```bash
   git commit -m "feat: add your feature description"
   ```

6. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```

7. **Create a Pull Request**
   - Describe your changes
   - Reference any related issues
   - Ensure all tests pass

---

## 🐛 Troubleshooting

### Issue: "No compiler is provided in this environment"
**Solution:** Ensure you have JDK (not JRE) installed and JAVA_HOME is set correctly.
```bash
java -version  # Should show "Java Development Kit"
javac -version # Should work
```

### Issue: "Port 8080 already in use"
**Solution:** Change the port in `application.properties`:
```properties
server.port=8081
```

### Issue: JWT token not working
**Solution:** 
1. Check token format: `Authorization: Bearer <token>`
2. Verify token hasn't expired (check `expires_in`)
3. Use refresh endpoint if expired
4. Ensure Bearer prefix is present

### Issue: H2 Console not accessible
**Solution:** Verify in `application.properties`:
```properties
spring.h2.console.enabled=true
```
Then access at: http://localhost:8080/h2-console

### Issue: Tests failing
**Solution:**
```bash
# Clean and rebuild
./mvnw clean install

# Run with more verbose output
./mvnw clean test -X
```

---

## 📞 Support

### Documentation
- **API Guide:** See [JWT_IMPLEMENTATION_GUIDE.md](JWT_IMPLEMENTATION_GUIDE.md)
- **Quick Reference:** See [JWT_QUICK_REFERENCE.md](JWT_QUICK_REFERENCE.md)
- **Project Details:** See [CLAUDE.md](CLAUDE.md)
- **Swagger UI:** http://localhost:8080/swagger-ui.html

### Common Issues
1. Check logs: Application logs show detailed error information
2. Enable debug logging:
   ```properties
   logging.level.org.springframework.security=DEBUG
   logging.level.com.backendapi.stocktradeapp=DEBUG
   ```
3. Review exception handlers in `exception/` package

### Getting Help
- Check existing documentation files
- Review test cases in `src/test/` for usage examples
- Check Spring Boot and Spring Security documentation
- Review JJWT library documentation: https://github.com/jwtk/jjwt

---

## 📜 License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

---

## 🙏 Acknowledgments

- Spring Boot & Spring Security frameworks
- JJWT library for JWT token management
- Springdoc OpenAPI for API documentation
- Community of open-source contributors

---

## 📊 Project Statistics

| Metric | Count |
|--------|-------|
| Java Source Files | 25 |
| Test Files | 1 |
| REST Endpoints | 14 |
| Service Methods | 13 |
| Repository Queries | 8 |
| Unit Tests | 14+ |
| Custom Exceptions | 4 |
| Lines of Code | 2500+ |

---

**Last Updated:** February 5, 2026  
**Status:** ✅ Production Ready  
**Version:** 1.0.0
