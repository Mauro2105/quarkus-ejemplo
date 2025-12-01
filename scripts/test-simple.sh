#!/bin/bash

echo "Testing Stratus API with minimal payload..."

curl -X POST http://localhost:8080/stratus \
  -H "Content-Type: application/json" \
  -d '{
  "estado": "SUCCESS",
  "fuente": "Stratus",
  "C07500": "570022933155",
  "C07503": 250000.0
}'

echo ""
