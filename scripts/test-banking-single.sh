#!/bin/bash

# 🔬 Test individual para ver logs detallados

echo "🧪 Single Request Test - See Thread Behavior"
echo "============================================="
echo ""

BASE_URL="http://localhost:8080"

echo "⚡ Testing REACTIVE endpoint (watch for thread switching)..."
curl -X POST "$BASE_URL/banking/reactive" \
  -H "Content-Type: application/json" \
  -d '{"transactionId":"SINGLE-R-001","accountFrom":"ACC-123","accountTo":"ACC-456","amount":1000,"transactionType":"TRANSFER","description":"Single reactive test"}' \
  | jq '.'

echo ""
echo "🐌 Testing BLOCKING endpoint (watch for same thread)..."
curl -X POST "$BASE_URL/banking/blocking" \
  -H "Content-Type: application/json" \
  -d '{"transactionId":"SINGLE-B-001","accountFrom":"ACC-123","accountTo":"ACC-456","amount":1000,"transactionType":"TRANSFER","description":"Single blocking test"}' \
  | jq '.'

echo ""
echo "💡 Check server logs to see:"
echo "   - Thread IDs and names at each step"
echo "   - Whether threads changed during processing"
echo "   - Time spent in each phase"
