#!/bin/bash

# 🧪 Script de prueba de carga - REACTIVO vs BLOQUEANTE
# 
# Este script envía múltiples requests concurrentes para demostrar:
# - Cómo los threads se comportan en modo reactivo vs bloqueante
# - Diferencias de performance bajo carga
# - Reutilización de threads en modo reactivo

echo "🚀 =============================================="
echo "🚀 PRUEBA DE CARGA - Banking API"
echo "🚀 =============================================="
echo ""

# Número de requests concurrentes
CONCURRENT_REQUESTS=10

echo "📊 Configuración:"
echo "  - Requests concurrentes: $CONCURRENT_REQUESTS"
echo "  - Endpoints: /banking/reactive y /banking/blocking"
echo ""

# Función para enviar request
send_request() {
    local endpoint=$1
    local tx_id=$2
    local label=$3
    
    curl -X POST "http://localhost:8080$endpoint" \
      -H "Content-Type: application/json" \
      -d "{\"transactionId\":\"$tx_id\",\"accountFrom\":\"ACC-123\",\"accountTo\":\"ACC-456\",\"amount\":1000,\"transactionType\":\"TRANSFER\",\"description\":\"Load test $label\"}" \
      -s -o /dev/null -w "%{http_code} - %{time_total}s\n"
}

echo "⚡ =============================================="
echo "⚡ TEST 1: REACTIVE ENDPOINT"
echo "⚡ =============================================="
echo ""

echo "Enviando $CONCURRENT_REQUESTS requests concurrentes..."
echo ""

start_reactive=$(date +%s%3N)

for i in $(seq 1 $CONCURRENT_REQUESTS); do
    (send_request "/banking/reactive" "RX-$i" "REACTIVE-$i") &
done

wait

end_reactive=$(date +%s%3N)
duration_reactive=$((end_reactive - start_reactive))

echo ""
echo "⚡ REACTIVE completado en: ${duration_reactive}ms"
echo ""

sleep 2

echo "🐌 =============================================="
echo "🐌 TEST 2: BLOCKING ENDPOINT"
echo "🐌 =============================================="
echo ""

echo "Enviando $CONCURRENT_REQUESTS requests concurrentes..."
echo ""

start_blocking=$(date +%s%3N)

for i in $(seq 1 $CONCURRENT_REQUESTS); do
    (send_request "/banking/blocking" "BL-$i" "BLOCKING-$i") &
done

wait

end_blocking=$(date +%s%3N)
duration_blocking=$((end_blocking - start_blocking))

echo ""
echo "🐌 BLOCKING completado en: ${duration_blocking}ms"
echo ""

echo "📊 =============================================="
echo "📊 RESULTADOS COMPARATIVOS"
echo "📊 =============================================="
echo ""
echo "⚡ REACTIVE:  ${duration_reactive}ms"
echo "🐌 BLOCKING:  ${duration_blocking}ms"
echo ""

if [ $duration_reactive -lt $duration_blocking ]; then
    improvement=$((duration_blocking - duration_reactive))
    percentage=$((improvement * 100 / duration_blocking))
    echo "✅ REACTIVE fue ${improvement}ms más rápido (${percentage}% mejor)"
else
    echo "⚠️  Resultados inesperados"
fi

echo ""
echo "💡 Revisa los logs de Quarkus para ver:"
echo "   - Thread IDs y nombres en cada paso"
echo "   - Reutilización de threads en modo REACTIVE"
echo "   - Threads bloqueados en modo BLOCKING"
echo ""
