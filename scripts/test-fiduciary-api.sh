#!/bin/bash

# 🧪 Test Fiduciary API Endpoint
# Este script prueba el endpoint de Fiduciaria con transformación ETL

echo "🧪 Testing Fiduciary API - ETL Transformation Demo"
echo "=================================================="
echo ""

# URL base
BASE_URL="http://localhost:8080"

# Test 1: Crear transacción EXITOSA
echo "📤 Test 1: Creating SUCCESSFUL fiduciary transaction..."
echo "Input: firstName='María', lastName='González'"
echo "Expected: fullCustomerName='María González'"
echo ""

curl -X POST "$BASE_URL/fiduciary" \
  -H "Content-Type: application/json" \
  -d '{
    "F01100": "TXN-FID-001",
    "F01200": "9876543210",
    "F01300": 25000.75,
    "F01400": "María",
    "F01500": "González",
    "F01600": "Banco Internacional",
    "fuente": "Fiduciaria",
    "estado": "SUCCESS"
  }' | jq .

echo ""
echo "✅ Should show fullCustomerName: 'María González'"
echo ""
echo "---------------------------------------------------"
echo ""

# Test 2: Crear transacción FALLIDA
echo "📤 Test 2: Creating FAILED fiduciary transaction..."
echo "Input: firstName='Juan', lastName='Pérez'"
echo "Expected: fullCustomerName='Juan Pérez'"
echo ""

curl -X POST "$BASE_URL/fiduciary" \
  -H "Content-Type: application/json" \
  -d '{
    "F01100": "TXN-FID-002",
    "F01200": "1234567890",
    "F01300": 15000.50,
    "F01400": "Juan",
    "F01500": "Pérez",
    "F01600": "Banco Nacional",
    "fuente": "Fiduciaria",
    "estado": "FAILURE"
  }' | jq .

echo ""
echo "✅ Should show fullCustomerName: 'Juan Pérez'"
echo ""
echo "---------------------------------------------------"
echo ""

# Test 3: Listar todas las transacciones
echo "📥 Test 3: Getting all fiduciary transactions..."
echo ""

curl -X GET "$BASE_URL/fiduciary" \
  -H "Accept: application/json" | jq .

echo ""
echo "---------------------------------------------------"
echo ""

# Test 4: Filtrar por estado SUCCESS
echo "📥 Test 4: Filtering by status SUCCESS..."
echo ""

curl -X GET "$BASE_URL/fiduciary/estado/SUCCESS" \
  -H "Accept: application/json" | jq .

echo ""
echo "---------------------------------------------------"
echo ""

# Test 5: Filtrar por estado FAILURE
echo "📥 Test 5: Filtering by status FAILURE..."
echo ""

curl -X GET "$BASE_URL/fiduciary/estado/FAILURE" \
  -H "Accept: application/json" | jq .

echo ""
echo "---------------------------------------------------"
echo ""

# Test 6: Obtener por ID
echo "📥 Test 6: Getting transaction by ID (1)..."
echo ""

curl -X GET "$BASE_URL/fiduciary/1" \
  -H "Accept: application/json" | jq .

echo ""
echo "---------------------------------------------------"
echo ""

echo "✅ All tests completed!"
echo ""
echo "🔍 KAFKA VERIFICATION:"
echo "Check Confluent Cloud for messages in:"
echo "  - fiduciaria-success (should have 1 message)"
echo "  - fiduciaria-failed (should have 1 message)"
echo ""
echo "Each message should contain the 'fullCustomerName' field with the combined value."
