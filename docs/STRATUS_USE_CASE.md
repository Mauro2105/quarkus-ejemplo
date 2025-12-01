# 🌟 CASO DE USO: STRATUS TRANSACTIONS

## 📊 Descripción General

Sistema completo de procesamiento de transacciones Stratus utilizando **Arquitectura Hexagonal** con Quarkus Reactive.

## 🏗️ Arquitectura Implementada

```
┌─────────────────────────────────────────────────────────┐
│                  INFRASTRUCTURE LAYER                    │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ StratusReso- │  │ StratusRepo- │  │    Kafka     │  │
│  │   urce (REST)│  │  sitory (H2) │  │   Adapter    │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│         │                  │                  │         │
└─────────┼──────────────────┼──────────────────┼─────────┘
          │                  │                  │
          ▼                  ▼                  ▼
┌─────────────────────────────────────────────────────────┐
│                   APPLICATION LAYER                      │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ CreateStratus│  │ GetStratus   │  │   Mappers    │  │
│  │   UseCase    │  │   UseCase    │  │              │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
│         │                  │                            │
└─────────┼──────────────────┼────────────────────────────┘
          │                  │
          ▼                  ▼
┌─────────────────────────────────────────────────────────┐
│                     DOMAIN LAYER                         │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ StratusTrans-│  │ StratusServi-│  │   Events &   │  │
│  │   action     │  │     ce       │  │    Ports     │  │
│  └──────────────┘  └──────────────┘  └──────────────┘  │
└─────────────────────────────────────────────────────────┘
```

## 🔄 Flujo de Procesamiento

1. **Cliente HTTP** envía JSON con 100+ campos
2. **StratusResource** (REST) recibe `Map<String, Object>`
3. **CreateStratusCommand** extrae campos clave
4. **CreateStratusUseCase** orquesta:
   - Crea `StratusTransaction` (domain model)
   - Persiste en H2
   - Determina tópico Kafka según `status`
   - Publica evento
5. **KafkaMessageBrokerAdapter** envía a:
   - `stratus-success` si status = "SUCCESS"
   - `stratus-failed` si status = "FAILURE"

## 📁 Estructura de Archivos

### Domain Layer
```
domain/
├── model/stratus/
│   └── StratusTransaction.java          # Modelo de dominio
├── event/
│   └── StratusTransactionCreatedEvent.java
├── port/
│   ├── message/MessageBrokerPort.java   # Puerto para Kafka
│   └── stratus/StratusRepositoryPort.java
└── service/stratus/
    └── StratusService.java              # Lógica de negocio
```

### Application Layer
```
application/
├── commands/stratus/
│   └── CreateStratusCommand.java        # Input desde API
├── dto/stratus/
│   └── StratusDto.java                  # Output hacia API
├── mapper/
│   └── StratusApplicationMapper.java    # DTO ↔ Domain
└── usecase/stratus/
    ├── CreateStratusUseCase.java
    └── GetStratusUseCase.java
```

### Infrastructure Layer
```
infrastructure/
├── adapter/
│   ├── KafkaMessageBrokerAdapter.java   # Implementa MessageBrokerPort
│   ├── persistence/stratus/
│   │   ├── StratusEntity.java           # JPA Entity
│   │   ├── StratusMapper.java           # Entity ↔ Domain
│   │   └── StratusRepositoryReactive.java
│   └── rest/stratus/
│       └── StratusResource.java         # REST Controller
```

## 🚀 Endpoints REST

### POST /stratus - Crear transacción
```bash
curl -X POST http://localhost:8080/stratus \
  -H "Content-Type: application/json" \
  -d '{
    "C07500": "570022933155",
    "C07503": 250000.0,
    "C07518": "Portal pyme VALENTINA QU",
    "C07545": "5265570022933155",
    "fuente": "Stratus",
    "status": "SUCCESS"
  }'
```

**Response**: `201 Created` con `StratusDto`

---

### GET /stratus - Listar todas
```bash
curl http://localhost:8080/stratus
```

**Response**: Array de `StratusDto`

---

### GET /stratus/{id} - Obtener por ID
```bash
curl http://localhost:8080/stratus/1
```

**Response**: `StratusDto` o `404 Not Found`

---

### GET /stratus/status/{status} - Filtrar por status
```bash
curl http://localhost:8080/stratus/status/SUCCESS
curl http://localhost:8080/stratus/status/FAILURE
```

**Response**: Array de `StratusDto` filtrado

---

## 📨 Kafka Topics

| Topic | Descripción | Cuándo se usa |
|-------|-------------|---------------|
| `stratus-success` | Transacciones exitosas | status = "SUCCESS" |
| `stratus-failed` | Transacciones fallidas | status = "FAILURE" |

### Configuración (application.properties)
```properties
# SUCCESS Topic
mp.messaging.outgoing.stratus-success-out.connector=smallrye-kafka
mp.messaging.outgoing.stratus-success-out.topic=stratus-success

# FAILED Topic
mp.messaging.outgoing.stratus-failed-out.connector=smallrye-kafka
mp.messaging.outgoing.stratus-failed-out.topic=stratus-failed
```

## 💾 Base de Datos H2

### Tabla: stratus_transactions
```sql
CREATE TABLE stratus_transactions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    transaction_id VARCHAR(255),
    account_number VARCHAR(255),
    amount DOUBLE,
    merchant_name VARCHAR(500),
    source VARCHAR(255),
    status VARCHAR(50),
    raw_data TEXT,
    created_at TIMESTAMP
);
```

## 🔧 Mappers

### Application Mapper
- **Propósito**: Convertir entre API (DTO) y Dominio
- **Implementación**: `StratusApplicationMapper`
- **Conversión**: `StratusDto ↔ StratusTransaction`

### Infrastructure Mapper
- **Propósito**: Convertir entre BD (Entity) y Dominio
- **Implementación**: `StratusMapper`
- **Conversión**: `StratusEntity ↔ StratusTransaction`

## 🎯 Diferencias Clave

### Commands vs DTOs vs Events

| Tipo | Propósito | Dirección | Ejemplo |
|------|-----------|-----------|---------|
| **Command** | Solicitud de acción (imperativo) | Cliente → Sistema | `CreateStratusCommand` |
| **DTO** | Respuesta de datos (presentación) | Sistema → Cliente | `StratusDto` |
| **Event** | Notificación de evento (pasado) | Sistema → Kafka/otros | `StratusTransactionCreatedEvent` |

### Example Flow:
```
1. Cliente envía datos
   ↓
2. CreateStratusCommand (Command) → "Crea esta transacción"
   ↓
3. Se procesa y guarda
   ↓
4. StratusDto (DTO) → Respuesta al cliente
   ↓
5. StratusTransactionCreatedEvent (Event) → Kafka
```

## 🧪 Testing

### Ejecutar tests automáticos:
```bash
./test-stratus-api.sh
```

### Prueba manual:
```bash
# 1. Iniciar Quarkus en dev mode
./mvnw quarkus:dev

# 2. Crear transacción SUCCESS
curl -X POST http://localhost:8080/stratus \
  -H "Content-Type: application/json" \
  -d '{
    "C07500": "123456",
    "C07503": 1000.0,
    "C07518": "Test Merchant",
    "fuente": "Stratus",
    "status": "SUCCESS"
  }'

# 3. Verificar en H2 Console
# http://localhost:8080/h2-console
# JDBC URL: jdbc:h2:mem:quarkus_db
# User: sa
# Password: sa

# 4. Query:
SELECT * FROM stratus_transactions;
```

## ⚡ Características Reactivas

Todo el stack usa **Mutiny** (`Uni<T>`):

```java
// Example: CreateStratusUseCase
public Uni<StratusTransaction> execute(CreateStratusCommand command) {
    return stratusService.save(transaction)
        .onItem().call(saved -> 
            messageBrokerPort.sendMessage(topic, event)
        );
}
```

**Ventajas**:
- Non-blocking I/O
- Mejor rendimiento bajo carga
- Composición de operaciones asíncronas

## 🔄 Kafka Genérico y Reutilizable

### Para agregar un nuevo tópico:

1. **Configurar en `application.properties`**:
```properties
mp.messaging.outgoing.nuevo-canal.connector=smallrye-kafka
mp.messaging.outgoing.nuevo-canal.topic=mi-nuevo-topic
mp.messaging.outgoing.nuevo-canal.value.serializer=io.quarkus.kafka.client.serialization.ObjectMapperSerializer
```

2. **Inyectar en `KafkaMessageBrokerAdapter`**:
```java
@Inject
public KafkaMessageBrokerAdapter(
    @Channel("users-out") Emitter<Object> userEmitter,
    @Channel("stratus-success-out") Emitter<Object> stratusSuccessEmitter,
    @Channel("stratus-failed-out") Emitter<Object> stratusFailedEmitter,
    @Channel("nuevo-canal") Emitter<Object> nuevoEmitter) { // ← NUEVO
    
    emitters.put("users-out", userEmitter);
    emitters.put("stratus-success-out", stratusSuccessEmitter);
    emitters.put("stratus-failed-out", stratusFailedEmitter);
    emitters.put("nuevo-canal", nuevoEmitter); // ← NUEVO
}
```

3. **Usar desde cualquier Use Case**:
```java
messageBrokerPort.sendMessage("nuevo-canal", miEvento);
```

## 📦 Datos de Ejemplo

El JSON de entrada puede tener 100+ campos. Los campos clave son:

| Campo | Descripción | Uso |
|-------|-------------|-----|
| `C07500` | Transaction ID | Identificador único |
| `C07545` | Account Number | Número de cuenta |
| `C07503` | Amount | Monto de la transacción |
| `C07518` | Merchant Name | Nombre del comercio |
| `fuente` | Source | Origen ("Stratus") |
| `status` | Status | "SUCCESS" o "FAILURE" |

El resto de campos se almacenan en `raw_data` como JSON completo.

## ✅ Validaciones

- ✅ Arquitectura Hexagonal correcta
- ✅ Separación de capas (Domain, Application, Infrastructure)
- ✅ Programación reactiva (Uni)
- ✅ Persistencia en H2
- ✅ Publicación a Kafka con enrutamiento dinámico
- ✅ Mappers en dos niveles (Application + Infrastructure)
- ✅ Commands, DTOs y Events bien diferenciados

## 🎉 Resultado Final

¡Sistema completo de procesamiento de transacciones Stratus con Arquitectura Hexagonal, programación reactiva y Kafka genérico!
