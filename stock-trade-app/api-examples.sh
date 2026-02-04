#!/bin/bash
# JWT Authentication API Examples
# This script demonstrates how to use the REST API with JWT authentication

BASE_URL="http://localhost:8080/api/v1"

# Colors for output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}=== Stock Trade API - JWT Authentication Examples ===${NC}\n"

# Step 1: Login and get JWT tokens
echo -e "${YELLOW}Step 1: Authenticate and get JWT tokens${NC}"
echo "Command: POST /auth/login"
echo ""

LOGIN_RESPONSE=$(curl -s -X POST $BASE_URL/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }')

echo -e "${GREEN}Response:${NC}"
echo $LOGIN_RESPONSE | jq '.'
echo ""

# Extract tokens from response
ACCESS_TOKEN=$(echo $LOGIN_RESPONSE | jq -r '.access_token')
REFRESH_TOKEN=$(echo $LOGIN_RESPONSE | jq -r '.refresh_token')
EXPIRES_IN=$(echo $LOGIN_RESPONSE | jq -r '.expires_in')

if [ "$ACCESS_TOKEN" = "null" ] || [ -z "$ACCESS_TOKEN" ]; then
  echo -e "${RED}ERROR: Failed to get access token. Make sure the server is running on $BASE_URL${NC}"
  exit 1
fi

echo -e "${YELLOW}Access Token (valid for $((EXPIRES_IN / 1000)) seconds):${NC}"
echo "$ACCESS_TOKEN"
echo ""
echo -e "${YELLOW}Refresh Token:${NC}"
echo "$REFRESH_TOKEN"
echo ""

# Step 2: Get all trades (protected endpoint)
echo -e "${YELLOW}Step 2: Get all trades (protected endpoint)${NC}"
echo "Command: GET /trades"
echo "Authentication: Bearer $ACCESS_TOKEN"
echo ""

curl -s -X GET "$BASE_URL/trades" \
  -H "Authorization: Bearer $ACCESS_TOKEN" | jq '.'

echo ""

# Step 3: Create a new trade (protected endpoint)
echo -e "${YELLOW}Step 3: Create a new trade (protected endpoint)${NC}"
echo "Command: POST /trades"
echo ""

TRADE_RESPONSE=$(curl -s -X POST "$BASE_URL/trades" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ACCESS_TOKEN" \
  -d '{
    "user": {
      "userId": "user123",
      "username": "admin",
      "email": "admin@example.com"
    },
    "symbol": "AAPL",
    "quantity": 100,
    "price": 150.50,
    "tradeType": "BUY"
  }')

echo -e "${GREEN}Response:${NC}"
echo $TRADE_RESPONSE | jq '.'
echo ""

# Extract trade ID if created successfully
TRADE_ID=$(echo $TRADE_RESPONSE | jq -r '.id')

if [ "$TRADE_ID" != "null" ] && [ ! -z "$TRADE_ID" ]; then
  echo -e "${YELLOW}Step 4: Get specific trade by ID (protected endpoint)${NC}"
  echo "Command: GET /trades/$TRADE_ID"
  echo ""
  
  curl -s -X GET "$BASE_URL/trades/$TRADE_ID" \
    -H "Authorization: Bearer $ACCESS_TOKEN" | jq '.'
  echo ""
fi

# Step 5: Test with invalid token
echo -e "${YELLOW}Step 5: Test protected endpoint with invalid token${NC}"
echo "Command: GET /trades"
echo "Authorization: Bearer INVALID_TOKEN"
echo ""

curl -s -X GET "$BASE_URL/trades" \
  -H "Authorization: Bearer INVALID_TOKEN" | jq '.'

echo ""

# Step 6: Refresh token
echo -e "${YELLOW}Step 6: Refresh access token${NC}"
echo "Command: POST /auth/refresh"
echo ""

REFRESH_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/refresh" \
  -H "Authorization: Bearer $REFRESH_TOKEN")

echo -e "${GREEN}Response:${NC}"
echo $REFRESH_RESPONSE | jq '.'
echo ""

NEW_ACCESS_TOKEN=$(echo $REFRESH_RESPONSE | jq -r '.access_token')

if [ "$NEW_ACCESS_TOKEN" != "null" ] && [ ! -z "$NEW_ACCESS_TOKEN" ]; then
  echo -e "${YELLOW}New Access Token:${NC}"
  echo "$NEW_ACCESS_TOKEN"
  echo ""
  
  echo -e "${YELLOW}Step 7: Use new access token${NC}"
  echo "Command: GET /trades"
  echo ""
  
  curl -s -X GET "$BASE_URL/trades" \
    -H "Authorization: Bearer $NEW_ACCESS_TOKEN" | jq '.'
fi

echo ""
echo -e "${GREEN}=== All examples completed successfully! ===${NC}"
