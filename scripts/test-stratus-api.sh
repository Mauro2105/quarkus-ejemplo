#!/bin/bash

# 🚀 Script de prueba para Stratus API
# Asegúrate de tener el servidor corriendo: ./mvnw quarkus:dev

BASE_URL="http://localhost:8080"

echo "=========================================="
echo "🧪 TESTING STRATUS API"
echo "=========================================="
echo ""

# TEST 1: Crear transacción SUCCESS
echo "📤 TEST 1: Crear transacción con status SUCCESS"
curl -X POST "${BASE_URL}/stratus" \
  -H "Content-Type: application/json" \
  -d '{
    "C07549": 200,
    "C07500": "570022933155",
    "C07550": 40,
    "C07501": 1000,
    "C07502": "",
    "C07503": 250000.0,
    "C07504": 250000.0,
    "C07560": 20251114120412,
    "C07561": 0.0,
    "C07505": 78494,
    "C07506": 120412,
    "C07507": 20251114,
    "C07508": 0,
    "C07509": "O",
    "C07563": 20250602,
    "C07510": 0,
    "C07543": 0,
    "C07564": 170,
    "C07544": 170,
    "C07511": "01",
    "C07579": "00",
    "C07545": "5265570022933155",
    "C07512": 0,
    "C07565": 0,
    "C07513": 51,
    "C07546": 51,
    "C07514": "078494",
    "C07515": "0000",
    "C07529": 0,
    "C07516": "004542",
    "C07517": "4844",
    "C07518": "Portal pyme VALENTINA QU",
    "C07528": "",
    "C07519": "00",
    "C07567": 1,
    "C07520": "",
    "C07525": "INDUSMART S.A.S.",
    "C07547": 170,
    "C07548": 170,
    "C07527": 5452.33,
    "C07537": "0001",
    "C07568": 5452.33,
    "C07569": "0550018500088481",
    "C07570": "0550016700326461",
    "C07535": "526557",
    "C07580": "589514",
    "C07521": "0000000001",
    "C07522": "N",
    "C07523": "N",
    "C07581": 0,
    "C07582": 0,
    "C07583": "0185",
    "C07524": "0000009019092885",
    "C07575": "INDUSMART",
    "C07576": "S.A.S.",
    "C07577": "",
    "C07578": "",
    "C07584": "1026295113",
    "C07585": 0,
    "C07586": "",
    "C07587": "KR 4 66 20",
    "C07588": "",
    "C07589": 0,
    "C07590": 0,
    "C07591": 0,
    "C07530": "000",
    "C07536": "4844",
    "C07552": "0550018500088481",
    "C07554": "003",
    "C07555": "000021",
    "C07556": "0013",
    "C07557": "0006",
    "C07558": "00000300",
    "C07559": 0.0,
    "C00400": 0,
    "C00401": 0.0,
    "C00402": 0,
    "C07593": "00 5265570022933155",
    "C07594": "5265570000",
    "C07595": "0185570022933155",
    "C07596": "31026295113",
    "C07601": "N",
    "C07526": 1,
    "C00403": "+",
    "C00404": "0A",
    "C07600": "C00078423",
    "C07602": 0,
    "C07551": 0,
    "C07592": "000000000000",
    "CR1001": "5",
    "CR1000": "31026295113",
    "CR1002": "12",
    "CR1003": "14",
    "CR1004": "11",
    "CR1005": "",
    "CR1006": 5452,
    "CR_EPJ_CodTrxCISM": 40,
    "CR275": 0,
    "CR180": "00",
    "CR181": "0001",
    "CR208": "",
    "CR281": "Portal pyme VALENTINA QU",
    "CR282": 25,
    "CR224": "9331555265570000",
    "CR226": "0185570022933155",
    "CR86": "12",
    "CR87": "04",
    "CR49": "11",
    "CR59": "8481",
    "CR125": "14",
    "CR127": "2025",
    "CR213": "57002293",
    "CR264": "",
    "CR221": "0000",
    "CR222": "",
    "CR229": "3155",
    "CR230": "12",
    "CR231": "04",
    "CR232": "14/11/2025",
    "CR261": "12",
    "CR280": "",
    "CR218": "0185570022933155",
    "C07566": "5",
    "C07541": "12",
    "C07542": 0,
    "C07597": "14",
    "C07598": "11",
    "C07599": "",
    "C08500": 0,
    "C08510": 0,
    "C08517": 40,
    "C08518": 0,
    "C07539": 0,
    "C07540": 0,
    "C07531": 0,
    "fuente": "Stratus",
    "status": "SUCCESS"
}'
echo -e "\n"

sleep 1

# TEST 2: Crear transacción FAILURE
echo "📤 TEST 2: Crear transacción con status FAILURE"
curl -X POST "${BASE_URL}/stratus" \
  -H "Content-Type: application/json" \
  -d '{
    "C07500": "123456789",
    "C07503": 150000.0,
    "C07518": "Merchant Test",
    "C07545": "9876543210",
    "fuente": "Stratus",
    "status": "FAILURE"
}'
echo -e "\n"

sleep 1

# TEST 3: Listar todas las transacciones
echo "📋 TEST 3: Listar todas las transacciones"
curl -X GET "${BASE_URL}/stratus" \
  -H "Accept: application/json" | jq .
echo -e "\n"

sleep 1

# TEST 4: Filtrar por SUCCESS
echo "✅ TEST 4: Filtrar transacciones SUCCESS"
curl -X GET "${BASE_URL}/stratus/status/SUCCESS" \
  -H "Accept: application/json" | jq .
echo -e "\n"

sleep 1

# TEST 5: Filtrar por FAILURE
echo "❌ TEST 5: Filtrar transacciones FAILURE"
curl -X GET "${BASE_URL}/stratus/status/FAILURE" \
  -H "Accept: application/json" | jq .
echo -e "\n"

# TEST 6: Obtener por ID
echo "🔍 TEST 6: Obtener transacción por ID (id=1)"
curl -X GET "${BASE_URL}/stratus/1" \
  -H "Accept: application/json" | jq .
echo -e "\n"

echo "=========================================="
echo "✅ TESTS COMPLETADOS"
echo "=========================================="
echo ""
echo "📊 Verificación en Kafka:"
echo "   - Topic 'stratus-success' debería tener 1 mensaje"
echo "   - Topic 'stratus-failed' debería tener 1 mensaje"
echo ""
echo "💾 Verificación en H2:"
echo "   - Tabla 'stratus_transactions' debería tener 2 registros"
echo ""
