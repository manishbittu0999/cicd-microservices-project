#!/bin/bash
set -e

ENVIRONMENT=$1
BASE_URL=${BASE_URL:-"http://localhost"}

echo "=========================================="
echo " Integration Tests - $ENVIRONMENT"
echo "=========================================="

PASS=0
FAIL=0

assert_status() {
  local DESC=$1; local URL=$2; local METHOD=$3; local DATA=$4; local EXPECTED=$5
  HTTP_CODE=$(curl -s -o /tmp/response.json -w "%{http_code}" -X "$METHOD" \
    -H "Content-Type: application/json" ${DATA:+-d "$DATA"} "$URL")
  if [ "$HTTP_CODE" == "$EXPECTED" ]; then
    echo "  [PASS] $DESC"
    PASS=$((PASS+1))
  else
    echo "  [FAIL] $DESC (expected $EXPECTED, got $HTTP_CODE)"
    cat /tmp/response.json
    FAIL=$((FAIL+1))
  fi
}

echo ""
echo "--- User Service Integration ---"
assert_status "Create user" \
  "$BASE_URL:8081/api/users" POST \
  '{"name":"Test User","email":"test@example.com","phoneNumber":"9999999999"}' "201"

USER_ID=$(cat /tmp/response.json | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

assert_status "Get user by ID" \
  "$BASE_URL:8081/api/users/$USER_ID" GET "" "200"

assert_status "Update user" \
  "$BASE_URL:8081/api/users/$USER_ID" PUT \
  '{"name":"Updated User","email":"test@example.com","phoneNumber":"8888888888"}' "200"

echo ""
echo "--- Product Service Integration ---"
assert_status "Create product" \
  "$BASE_URL:8082/api/products" POST \
  '{"name":"Test Product","description":"A test product","price":299.99,"stock":100,"category":"Test"}' "201"

PRODUCT_ID=$(cat /tmp/response.json | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

assert_status "Get product by ID" \
  "$BASE_URL:8082/api/products/$PRODUCT_ID" GET "" "200"

assert_status "Update stock" \
  "$BASE_URL:8082/api/products/$PRODUCT_ID/stock?quantity=-5" PATCH "" "200"

echo ""
echo "--- Order Service Integration ---"
assert_status "Create order" \
  "$BASE_URL:8083/api/orders" POST \
  "{\"userId\":$USER_ID,\"productId\":$PRODUCT_ID,\"quantity\":2,\"shippingAddress\":\"123 Test St\"}" "201"

ORDER_ID=$(cat /tmp/response.json | grep -o '"id":[0-9]*' | head -1 | cut -d: -f2)

assert_status "Get order by ID" \
  "$BASE_URL:8083/api/orders/$ORDER_ID" GET "" "200"

assert_status "Update order status" \
  "$BASE_URL:8083/api/orders/$ORDER_ID/status?status=CONFIRMED" PATCH "" "200"

echo ""
echo "=========================================="
echo " Results: $PASS passed, $FAIL failed"
echo "=========================================="
[ $FAIL -eq 0 ] && exit 0 || exit 1
