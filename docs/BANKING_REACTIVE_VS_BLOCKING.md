# 🏦 BANKING - Demostración de Reactividad vs Bloqueo en Quarkus

## 📚 Índice
1. [Visión General](#visión-general)
2. [Arquitectura Completa](#arquitectura-completa)
3. [Reactive vs Blocking](#reactive-vs-blocking)
4. [Visualización de Threads](#visualización-de-threads)
5. [Cómo Probarlo](#cómo-probarlo)
6. [Resultados Esperados](#resultados-esperados)

---

## 🎯 Visión General

Este módulo **Banking** demuestra las diferencias fundamentales entre:
- ⚡ **Programación REACTIVA** (Uni<>, non-blocking)
- 🐌 **Programación BLOQUEANTE** (tradicional, blocking)

### ¿Qué se implementó?

Dos endpoints idénticos en funcionalidad pero diferentes en implementación:

| Endpoint | Tipo | Thread Model | URL |
|----------|------|--------------|-----|
| **Reactive** | Non-blocking | Event Loop | `POST /banking/reactive` |
| **Blocking** | Blocking | Worker Threads | `POST /banking/blocking` |

Ambos:
1. Reciben una transacción bancaria
2. Simulan procesamiento externo (500ms)
3. Guardan en BD
4. Retornan respuesta con metadata de threads

---

## 🏛️ Arquitectura Completa

### Domain Layer (Núcleo del Negocio)

```
domain/
├── model/
│   └── banking/
│       └── BankingTransaction.java  ← Entidad pura de negocio
├── port/
│   └── banking/
│       └── BankingRepositoryPort.java  ← Interface (contrato)
└── service/
    └── banking/
        └── BankingService.java  ← Lógica de negocio
```

**BankingService** tiene DOS métodos clave:

```java
// ⚡ REACTIVO - NO bloquea el thread
public Uni<BankingTransaction> processTransactionReactive(BankingTransaction tx) {
    return Uni.createFrom().item(tx)
            .onItem().delayIt().by(Duration.ofMillis(500))  // Thread LIBERADO
            .onItem().transform(/* procesar */);
}

// 🐌 BLOQUEANTE - BLOQUEA el thread
public BankingTransaction processTransactionBlocking(BankingTransaction tx) {
    Thread.sleep(500);  // Thread BLOQUEADO
    return tx;
}
```

### Application Layer (Casos de Uso)

```
application/
├── commands/
│   └── banking/
│       └── CreateBankingCommand.java  ← Input del API
├── dto/
│   └── banking/
│       └── BankingDto.java  ← Output del API
├── mapper/
│   └── BankingApplicationMapper.java  ← Domain ↔ DTO
└── usecase/
    └── banking/
        ├── CreateBankingReactiveUseCase.java  ⚡
        └── CreateBankingBlockingUseCase.java  🐌
```

### Infrastructure Layer (Adaptadores)

```
infrastructure/
├── adapter/
│   ├── persistence/
│   │   └── banking/
│   │       ├── BankingEntity.java
│   │       ├── BankingMapper.java
│   │       └── BankingRepositoryReactive.java
│   └── rest/
│       └── banking/
│           ├── BankingReactiveResource.java  ⚡
│           └── BankingBlockingResource.java  🐌
```

---

## ⚡ Reactive vs Blocking

### Modelo REACTIVO

```
┌─────────────────────────────────────────────────────────┐
│ REQUEST 1                                               │
│   Thread-1 ──┐                                         │
│              │ (processing)                             │
│              └──── Thread LIBERADO ────┐                │
│                                        │                │
│ REQUEST 2                              │                │
│   Thread-1 (REUTILIZADO) ──┐           │               │
│                            │           │                │
│                            └─ Thread LIBERADO ─┐        │
│                                                │        │
│ REQUEST 3                                      │        │
│   Thread-1 (REUTILIZADO OTRA VEZ) ──┐          │       │
│                                     │          │        │
│   (500ms después)                   │          │        │
│   Thread-1 ← Continúa REQUEST 1 ────┘          │       │
│   Thread-2 ← Continúa REQUEST 2 ───────────────┘       │
│   Thread-1 ← Continúa REQUEST 3 ───────────────────────┘
└─────────────────────────────────────────────────────────┘

🎯 Un MISMO thread maneja MÚLTIPLES requests
✅ Thread no se bloquea durante I/O
✅ Escalabilidad alta (miles de requests con pocos threads)
```

### Modelo BLOQUEANTE

```
┌─────────────────────────────────────────────────────────┐
│ REQUEST 1                                               │
│   Thread-1 ──────── BLOQUEADO (500ms) ──────→ Response │
│                                                         │
│ REQUEST 2                                               │
│   Thread-2 ──────── BLOQUEADO (500ms) ──────→ Response │
│                                                         │
│ REQUEST 3                                               │
│   Thread-3 ──────── BLOQUEADO (500ms) ──────→ Response │
└─────────────────────────────────────────────────────────┘

❌ Un thread POR REQUEST
❌ Thread bloqueado durante TODO el procesamiento
❌ Escalabilidad limitada (pool de threads se agota)
```

---

## 🔬 Visualización de Threads

### Logging Implementado

Cada componente loggea:
- **Thread ID**: Identificador único del thread
- **Thread Name**: Nombre del thread (ej: `executor-thread-1`, `vert.x-eventloop-thread-2`)
- **Timestamp**: Cuándo ocurre cada operación
- **Transaction ID**: Para seguir el flujo

### Ejemplo de Logs - REACTIVO

```log
⚡ [REACTIVE-API] REQUEST START - Thread[25-executor-thread-1] - TX: RX-001
⚡ [REACTIVE-UC] START - Thread[25-executor-thread-1] - TX: RX-001
⚡ [REACTIVE] Processing START - Thread[25-executor-thread-1] - TX: RX-001

(Thread LIBERADO durante 500ms - puede procesar otros requests)

⚡ [REACTIVE] Processing END - Thread[30-vert.x-eventloop-thread-2] - TX: RX-001
🔄 [REACTIVE] Thread SWITCH detected! Before: executor-thread-1 → After: vert.x-eventloop-thread-2

⚡ [REACTIVE-UC] After processing - Thread[30-vert.x-eventloop-thread-2]
💾 [REPO] Saving - Thread[30-vert.x-eventloop-thread-2] - TX: RX-001
⚡ [REACTIVE-API] REQUEST END - Thread[30-vert.x-eventloop-thread-2] - Duration: 520ms
🔄 [REACTIVE-API] Thread CHANGED! Start: executor-thread-1 → End: vert.x-eventloop-thread-2
```

**Observaciones:**
- ✅ Thread CAMBIÓ durante el procesamiento
- ✅ El thread-1 quedó LIBRE para otras requests
- ✅ thread-2 continuó el procesamiento después del delay

### Ejemplo de Logs - BLOQUEANTE

```log
🐌 [BLOCKING-API] REQUEST START - Thread[40-executor-thread-5] - TX: BX-001
🐌 [BLOCKING-UC] START - Thread[40-executor-thread-5] - TX: BX-001
🐌 [BLOCKING] Processing START - Thread[40-executor-thread-5] - TX: BX-001

(Thread BLOQUEADO durante 500ms - NO puede hacer nada más)

🐌 [BLOCKING] Processing END - Thread[40-executor-thread-5] - TX: BX-001
🐌 [BLOCKING-UC] After processing - Thread[40-executor-thread-5]
💾 [REPO] Saving - Thread[40-executor-thread-5] - TX: BX-001
🐌 [BLOCKING-API] REQUEST END - Thread[40-executor-thread-5] - Duration: 510ms
✅ [BLOCKING-API] SAME thread throughout (expected for blocking)
```

**Observaciones:**
- ✅ MISMO thread durante TODO el flujo
- ❌ Thread BLOQUEADO 510ms completos
- ❌ No puede procesar otras requests mientras tanto

---

## 🧪 Cómo Probarlo

### 1. Iniciar la aplicación

```bash
./dev.sh
# o
./mvnw quarkus:dev
```

### 2. Test Individual (Ver logs detallados)

```bash
./test-banking-single.sh
```

Verás:
- Request a `/banking/reactive`
- Request a `/banking/blocking`
- Metadata de threads en la respuesta JSON

**Respuesta Ejemplo:**

```json
{
  "transaction": {
    "id": 1,
    "transactionId": "SINGLE-R-001",
    "amount": 1000.0,
    "status": "SUCCESS"
  },
  "metadata": {
    "mode": "REACTIVE",
    "startThread": "executor-thread-1",
    "endThread": "vert.x-eventloop-thread-2",
    "threadChanged": true,
    "totalDurationMs": 520
  }
}
```

### 3. Test de Carga (Ver comportamiento bajo presión)

```bash
./test-banking-load.sh
```

Envía 10 requests concurrentes a cada endpoint y muestra:
- Tiempo total REACTIVE
- Tiempo total BLOCKING
- Comparación de performance

---

## 📊 Resultados Esperados

### Con 10 Requests Concurrentes

| Métrica | Reactive | Blocking | Diferencia |
|---------|----------|----------|------------|
| **Threads usados** | 2-4 threads | 10 threads | **75% menos threads** |
| **Tiempo total** | ~1-2 segundos | ~5-10 segundos | **5x más rápido** |
| **Memoria** | Baja | Alta | **Menos memoria** |
| **CPU idle** | Alto (threads libres) | Bajo (threads bloqueados) | **Mejor uso de CPU** |

### ¿Por qué Reactive es más rápido?

```
REACTIVE (paralelismo real):
┌────────────────────────────────────┐
│ T0: 10 requests inician (2 threads)│
│ T1: Threads LIBERADOS durante I/O  │
│ T2: Procesamiento continúa en       │
│     cualquier thread disponible    │
│ T500: Todas terminan ~1-2s         │
└────────────────────────────────────┘

BLOCKING (serialización):
┌────────────────────────────────────┐
│ T0: 10 requests inician (10 threads)│
│ T1-T500: Threads BLOQUEADOS         │
│ T500: Todas terminan ~5-10s        │
│ (Limitado por pool de threads)     │
└────────────────────────────────────┘
```

---

## 🎓 Conceptos Clave

### 1. Event Loop (Reactive)

```java
// No bloquea - retorna inmediatamente
Uni<String> result = service.callExternalAPI()
    .onItem().transform(response -> process(response));
// Thread queda LIBRE aquí
```

### 2. Thread Sleep (Blocking)

```java
// Bloquea - thread espera 500ms sin hacer nada
Thread.sleep(500);
// Thread BLOQUEADO aquí
```

### 3. Uni<> vs Return Directo

```java
// REACTIVE - Non-blocking
Uni<BankingTransaction> reactive() {
    return Uni.createFrom().item(...)
        .onItem().delayIt().by(Duration.ofMillis(500));
}

// BLOCKING - Blocking
BankingTransaction blocking() {
    Thread.sleep(500);
    return transaction;
}
```

---

## 🚀 Mejores Prácticas

### ✅ Cuándo usar REACTIVE

- **Alta concurrencia**: Miles de requests simultáneas
- **I/O intensivo**: Llamadas a APIs, BD, Kafka
- **Streaming**: Procesamiento de datos en tiempo real
- **Microservicios**: Comunicación entre servicios

### ✅ Cuándo usar BLOCKING

- **CPU intensivo**: Cálculos matemáticos pesados
- **Código legacy**: Librerías que usan Thread.sleep()
- **Debugging simple**: Más fácil de debuggear
- **Baja concurrencia**: Pocas requests simultáneas

---

## 📈 Métricas a Observar

Al ejecutar las pruebas, monitorea:

1. **Número de threads activos**: `jconsole` o logs
2. **CPU usage**: `top` o `htop`
3. **Response times**: Metadata en respuestas
4. **Thread switching**: Logs de cambio de thread

---

## 🎯 Conclusión

Este ejemplo demuestra que:

1. ⚡ **Reactive** usa MENOS threads para MÁS work
2. 🐌 **Blocking** usa UN thread POR request
3. 📊 **Reactive** escala MEJOR bajo carga
4. 🔄 **Threads** se REUTILIZAN en modo reactivo
5. 🚀 **Performance** mejora dramáticamente con alta concurrencia

**La reactividad NO es sobre velocidad, es sobre ESCALABILIDAD** 🎯
