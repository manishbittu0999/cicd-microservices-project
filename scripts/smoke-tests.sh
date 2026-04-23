#!/bin/bash
set -e

ENVIRONMENT=$1
BASE_URL=${BASE_URL:-"http://localhost"}

echo "Running smoke tests against $ENVIRONMENT ($BASE_URL)..."

check() {
  local NAME=$1
  local URL=$2
  local EXPECTED=$3
  HTTP_CODE=$(curl -s -o /dev/null -w "%{http_code}" "$URL")
  if [ "$HTTP_CODE" == "$EXPECTED" ]; then
    echo "  [PASS] $NAME -> HTTP $HTTP_CODE"
  else
    echo "  [FAIL] $NAME -> Expected $EXPECTED, got $HTTP_CODE"
    exit 1
  fi
}

echo "--- User Service ---"
check "User health"    "$BASE_URL:8081/api/users/health"    "200"
check "User list"      "$BASE_URL:8081/api/users"            "200"

echo "--- Product Service ---"
check "Product health" "$BASE_URL:8082/api/products/health"  "200"
check "Product list"   "$BASE_URL:8082/api/products"         "200"

echo "--- Order Service ---"
check "Order health"   "$BASE_URL:8083/api/orders/health"    "200"
check "Order list"     "$BASE_URL:8083/api/orders"           "200"

echo ""
echo "All smoke tests passed!"
