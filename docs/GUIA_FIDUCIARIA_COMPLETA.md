# 🏦 GUÍA COMPLETA: Fiduciaria con Arquitectura Hexagonal y ETL

## 📚 Contenido

1. [¿Qué es Arquitectura Hexagonal?](#1-qué-es-arquitectura-hexagonal)
2. [Estructura Completa Fiduciaria](#2-estructura-completa-fiduciaria)
3. [Flujo Paso a Paso](#3-flujo-paso-a-paso)
4. [Transformación ETL Detallada](#4-transformación-etl-detallada)
5. [Responsabilidades por Capa](#5-responsabilidades-por-capa)
6. [¿Por qué DOS Mappers?](#6-por-qué-dos-mappers)
7. [Cómo Usar](#7-cómo-usar)
8. [Preguntas Frecuentes](#8-preguntas-frecuentes)

---

## 1. ¿Qué es Arquitectura Hexagonal?

### Concepto Central

Separa el código en **3 capas concéntricas**:

```
┌─────────────────────────────────────────────────────────┐
│         INFRASTRUCTURE (Adaptadores)                    │
│  ┌───────────────────────────────────────────────────┐  │
│  │      APPLICATION (Casos de Uso)                   │  │
│  │  ┌─────────────────────────────────────────────┐  │  │
│  │  │    DOMAIN (Lógica de Negocio PURA)         │  │  │
│  │  │  • No frameworks                            │  │  │
│  │  │  • Solo reglas de negocio                   │  │  │
│  │  │  • Testeable sin infraestructura            │  │  │
│  │  └─────────────────────────────────────────────┘  │  │
│  │  Orquesta Domain para ejecutar casos de uso      │  │
│  └───────────────────────────────────────────────────┘  │
│  Conecta con mundo exterior (REST, DB, Kafka)          │
└─────────────────────────────────────────────────────────┘
```

### Reglas de Dependencia

```
Infrastructure ──┐
                 ├──→ APPLICATION ──→ DOMAIN
Application ─────┘

✅ Infrastructure depende de Application
✅ Application depende de Domain
❌ Domain NO depende de NADA
```

### ¿Por qué Hexagonal?

| Ventaja | Descripción |
|---------|-------------|
| **🧪 Testeable** | Domain se prueba sin BD/HTTP/Kafka |
| **🔄 Flexible** | Cambias BD sin tocar lógica |
| **📦 Reutilizable** | Domain sirve para REST/gRPC/CLI |
| **🛡️ Protegida** | Lógica de negocio aislada |

---

## 2. Estructura Completa Fiduciaria

### Vista de Directorio

```
src/main/java/org/acme/
│
├── domain/                                    ← ❤️ CORAZÓN
│   ├── model/fiduciaria/
│   │   └── FiduciaryTransaction.java         Entidad de negocio
│   ├── port/fiduciaria/
│   │   └── FiduciaryRepositoryPort.java      Interface (contrato)
│   ├── service/fiduciaria/
│   │   └── FiduciaryService.java             Lógica de negocio
│   └── event/
│       └── FiduciaryTransactionCreatedEvent.java  Evento
│
├── application/                               ← 🎯 ORQUESTACIÓN
│   ├── commands/fiduciaria/
│   │   └── CreateFiduciaryCommand.java       Input API
│   ├── dto/fiduciaria/
│   │   └── FiduciaryDto.java                 Output API
│   ├── mapper/
│   │   └── FiduciaryApplicationMapper.java   Domain → DTO (CON transformación)
│   └── usecase/fiduciaria/
│       ├── CreateFiduciaryUseCase.java       Crear
│       └── GetFiduciaryUseCase.java          Consultar
│
└── infrastructure/                            ← 🔧 ADAPTADORES
    └── adapter/
        ├── persistence/fiduciaria/
        │   ├── FiduciaryEntity.java          JPA Entity
        │   ├── FiduciaryMapper.java          Domain ↔ Entity (SIN transformación)
        │   └── FiduciaryRepositoryReactive.java  Implementa Port
        ├── rest/fiduciaria/
        │   └── FiduciaryResource.java        REST Controller
        └── messaging/
            └── KafkaMessageBrokerAdapter.java  Kafka Publisher
```

### Archivos Clave

| Archivo | Capa | Propósito |
|---------|------|-----------|
| `FiduciaryTransaction` | Domain | Modelo de negocio con `getFullCustomerName()` |
| `FiduciaryService` | Domain | Validaciones + lógica de routing |
| `FiduciaryRepositoryPort` | Domain | Interface (contrato para BD) |
| `CreateFiduciaryCommand` | Application | Input desde API REST |
| `FiduciaryDto` | Application | Output hacia API REST |
| `FiduciaryApplicationMapper` | Application | Domain → DTO **CON** ETL |
| `CreateFiduciaryUseCase` | Application | Coordina todo el flujo |
| `FiduciaryEntity` | Infrastructure | JPA Entity para H2 |
| `FiduciaryMapper` | Infrastructure | Domain ↔ Entity **SIN** ETL |
| `FiduciaryRepositoryReactive` | Infrastructure | Implementa Port con JPA |
| `FiduciaryResource` | Infrastructure | Endpoint REST `/fiduciary` |

---

## 3. Flujo Paso a Paso

### Request: Crear Transacción Fiduciaria

```json
POST /fiduciary
{
  "F01100": "María",          ← firstName
  "F01200": "González",       ← lastName
  "F01300": 200000.00,        ← amount
  "F01400": "PENSION_FUND",   ← transactionType
  "F01500": "ACC999888",      ← accountNumber
  "F01600": "INV777"          ← investmentId
}
```

### Pasos Internos

```
┌──────────────────────────────────────────────────────────────────┐
│ PASO 1: REST ADAPTER (Infrastructure)                           │
└──────────────────────────────────────────────────────────────────┘
FiduciaryResource.createFiduciary(CreateFiduciaryCommand)
  ↓ Inyecta Command
  ↓

┌──────────────────────────────────────────────────────────────────┐
│ PASO 2: USE CASE (Application)                                  │
└──────────────────────────────────────────────────────────────────┘
CreateFiduciaryUseCase.execute(command)
  ├─ Map Command → Domain (FiduciaryTransaction)
  │    firstName: "María"
  │    lastName: "González"
  │    amount: 200000.00
  │
  ├─ Validar con FiduciaryService.validateTransaction()
  │    ✓ amount > 0
  │    ✓ transactionType válido
  │
  ├─ Guardar vía Port → repositorio.save(transaction)
  │
  ├─ Map Domain → DTO (¡AQUÍ ocurre ETL!)
  │    firstName: "María"
  │    lastName: "González"
  │    fullCustomerName: "María González"  ← ⭐ TRANSFORMADO
  │
  ├─ Crear evento FiduciaryTransactionCreatedEvent
  │    fullCustomerName: "María González"  ← Incluye transformación
  │
  ├─ Determinar topic Kafka (FiduciaryService.determineKafkaTopic)
  │    amount > 100000 → "fiduciaria-success-out"
  │
  └─ Publicar a Kafka vía MessageBrokerPort

┌──────────────────────────────────────────────────────────────────┐
│ PASO 3: PERSISTENCE ADAPTER (Infrastructure)                    │
└──────────────────────────────────────────────────────────────────┘
FiduciaryRepositoryReactive.save(transaction)
  ├─ Map Domain → Entity (FiduciaryMapper)
  │    firstName: "María"       → entity.firstName
  │    lastName: "González"     → entity.lastName
  │    (NO se guarda fullCustomerName - normalización)
  │
  ├─ entityManager.persist(entity)
  │    INSERT INTO fiduciary_transactions
  │    (first_name, last_name, amount, ...)
  │    VALUES ('María', 'González', 200000.00, ...)
  │
  └─ Map Entity → Domain
       Retornar FiduciaryTransaction con ID generado

┌──────────────────────────────────────────────────────────────────┐
│ PASO 4: MESSAGING ADAPTER (Infrastructure)                      │
└──────────────────────────────────────────────────────────────────┘
KafkaMessageBrokerAdapter.publish("fiduciaria-success-out", event)
  ├─ Encuentra Emitter por topic
  ├─ Serializa evento a JSON
  └─ Envía a Kafka:
       Topic: fiduciaria-success-out
       Payload: {
         "transactionId": "...",
         "fullCustomerName": "María González",  ← Transformado
         "amount": 200000.00,
         "status": "SUCCESS"
       }

┌──────────────────────────────────────────────────────────────────┐
│ PASO 5: RESPUESTA (Infrastructure)                              │
└──────────────────────────────────────────────────────────────────┘
HTTP 201 Created
{
  "id": 1,
  "firstName": "María",
  "lastName": "González",
  "fullCustomerName": "María González",  ← ⭐ TRANSFORMACIÓN VISIBLE
  "amount": 200000.00,
  "transactionType": "PENSION_FUND",
  "status": "SUCCESS"
}
```

---

## 4. Transformación ETL Detallada

### ¿Qué es ETL?

- **E**xtract: Obtener `firstName` y `lastName`
- **T**ransform: Combinar → `fullCustomerName`
- **L**oad: Exponer en API y Kafka

### Punto 1: Domain Model (Definición)

```java
// FiduciaryTransaction.java (Domain)
public class FiduciaryTransaction {
    private String firstName;
    private String lastName;
    
    // ⭐ Método de transformación
    public String getFullCustomerName() {
        if (firstName == null || lastName == null) {
            return "";
        }
        return firstName + " " + lastName;
    }
}
```

**Propósito**: Encapsular la lógica de transformación en el Domain

### Punto 2: Application Mapper (Ejecución)

```java
// FiduciaryApplicationMapper.java
@Mapper(componentModel = "cdi")
public interface FiduciaryApplicationMapper {
    
    @Mapping(target = "fullCustomerName", 
             expression = "java(transaction.getFullCustomerName())")
    FiduciaryDto toDto(FiduciaryTransaction transaction);
}
```

**Propósito**: Ejecutar la transformación al mapear Domain → DTO

**MapStruct genera:**

```java
public class FiduciaryApplicationMapperImpl {
    public FiduciaryDto toDto(FiduciaryTransaction tx) {
        FiduciaryDto dto = new FiduciaryDto();
        dto.setFirstName(tx.getFirstName());
        dto.setLastName(tx.getLastName());
        dto.setFullCustomerName(tx.getFullCustomerName());  // ← Llamada
        // ...
        return dto;
    }
}
```

### Punto 3: Event Publishing

```java
// CreateFiduciaryUseCase.java
FiduciaryTransactionCreatedEvent event = 
    FiduciaryTransactionCreatedEvent.builder()
        .fullCustomerName(saved.getFullCustomerName())  // ← Transformado
        .build();
```

**Resultado en Kafka:**

```json
{
  "transactionId": "TX-001",
  "fullCustomerName": "María González",
  "amount": 200000.00,
  "status": "SUCCESS"
}
```

### Flujo Completo de la Transformación

```
┌──────────────────────────────────────────────────────────────┐
│ INPUT (Command)                                              │
│   firstName: "María"                                         │
│   lastName: "González"                                       │
└──────────────────────────────────────────────────────────────┘
                         ↓
┌──────────────────────────────────────────────────────────────┐
│ DOMAIN MODEL (FiduciaryTransaction)                         │
│   firstName: "María"                                         │
│   lastName: "González"                                       │
│   getFullCustomerName() → "María González"                   │
└──────────────────────────────────────────────────────────────┘
                         ↓
┌──────────────────────────────────────────────────────────────┐
│ PERSISTENCE (FiduciaryEntity)                                │
│   Guarda SIN transformación (normalización):                 │
│   first_name: "María"                                        │
│   last_name: "González"                                      │
└──────────────────────────────────────────────────────────────┘
                         ↓
┌──────────────────────────────────────────────────────────────┐
│ OUTPUT (DTO & Event)                                         │
│   firstName: "María"                                         │
│   lastName: "González"                                       │
│   fullCustomerName: "María González"  ← ⭐ TRANSFORMADO       │
└──────────────────────────────────────────────────────────────┘
```

---

## 5. Responsabilidades por Capa

### 🟢 DOMAIN LAYER

**Ubicación**: `domain/`

**Contiene**:
- ✅ Entidades de negocio (`FiduciaryTransaction`)
- ✅ Servicios de dominio (`FiduciaryService`)
- ✅ Interfaces/Ports (`FiduciaryRepositoryPort`)
- ✅ Eventos (`FiduciaryTransactionCreatedEvent`)
- ✅ Excepciones de negocio
- ✅ **Lógica de transformación** (`getFullCustomerName()`)

**NO contiene**:
- ❌ Anotaciones de framework (`@Entity`, `@POST`)
- ❌ Referencias a BD, HTTP, Kafka
- ❌ Dependencias externas

**Ejemplo: FiduciaryService.java**

```java
@ApplicationScoped
public class FiduciaryService {
    
    // ⭐ Validación de negocio
    public void validateTransaction(FiduciaryTransaction tx) {
        if (tx.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (tx.getFirstName() == null || tx.getFirstName().isBlank()) {
            throw new IllegalArgumentException("First name required");
        }
    }
    
    // ⭐ Lógica de routing
    public String determineKafkaTopic(FiduciaryTransaction tx) {
        return tx.getAmount() > 100000 
            ? "fiduciaria-success-out" 
            : "fiduciaria-failed-out";
    }
}
```

---

### 🟡 APPLICATION LAYER

**Ubicación**: `application/`

**Contiene**:
- ✅ Use Cases (`CreateFiduciaryUseCase`)
- ✅ Commands (input) (`CreateFiduciaryCommand`)
- ✅ DTOs (output) (`FiduciaryDto`)
- ✅ Mappers Application (`FiduciaryApplicationMapper`)

**NO contiene**:
- ❌ Lógica de negocio (va en Domain)
- ❌ Detalles de BD (va en Infrastructure)

**Responsabilidad**: Orquestar (coordinar) pero NO decidir

**Ejemplo: CreateFiduciaryUseCase.java**

```java
@ApplicationScoped
public class CreateFiduciaryUseCase {
    
    @Inject FiduciaryRepositoryPort repository;
    @Inject FiduciaryService domainService;
    @Inject MessageBrokerPort messageBroker;
    @Inject FiduciaryApplicationMapper mapper;
    
    public Response execute(CreateFiduciaryCommand command) {
        // 1. Command → Domain
        FiduciaryTransaction tx = buildTransaction(command);
        
        // 2. Validar (delega a Domain)
        domainService.validateTransaction(tx);
        
        // 3. Guardar (usa Port)
        FiduciaryTransaction saved = 
            repository.save(tx).await().indefinitely();
        
        // 4. Domain → DTO (con transformación)
        FiduciaryDto dto = mapper.toDto(saved);
        
        // 5. Evento
        FiduciaryTransactionCreatedEvent event = 
            buildEvent(saved);
        
        // 6. Kafka (delega topic a Domain)
        String topic = domainService.determineKafkaTopic(saved);
        messageBroker.publish(topic, event);
        
        // 7. Respuesta
        return Response.status(201).entity(dto).build();
    }
}
```

**Observa**: Solo coordina, NO tiene lógica de negocio

---

### 🔵 INFRASTRUCTURE LAYER

**Ubicación**: `infrastructure/adapter/`

**Subdivisiones**:

```
infrastructure/adapter/
├── persistence/     ← JPA, Entities, Repositories
├── rest/            ← JAX-RS, Controllers
├── messaging/       ← Kafka, Emitters
└── external/        ← APIs externas
```

**Responsabilidad**: Implementar Ports definidos por Domain

#### Persistence Adapter

**FiduciaryEntity.java**

```java
@Entity
@Table(name = "fiduciary_transactions")
public class FiduciaryEntity extends PanacheEntityBase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    
    // ⭐ Campos ATÓMICOS (sin fullCustomerName)
    @Column(name = "first_name")
    public String firstName;
    
    @Column(name = "last_name")
    public String lastName;
    
    public Double amount;
}
```

**¿Por qué NO guardamos `fullCustomerName`?**

✅ **Normalización**: Evita redundancia
✅ **Single source of truth**: firstName + lastName es la fuente
✅ **Flexibilidad**: Cambiar regla sin alterar BD

**FiduciaryMapper.java**

```java
@Mapper(componentModel = "cdi")
public interface FiduciaryMapper {
    
    // Domain → Entity (SIN transformación)
    FiduciaryEntity toEntity(FiduciaryTransaction tx);
    
    // Entity → Domain (SIN transformación)
    FiduciaryTransaction toDomain(FiduciaryEntity entity);
}
```

**FiduciaryRepositoryReactive.java**

```java
@ApplicationScoped
public class FiduciaryRepositoryReactive implements FiduciaryRepositoryPort {
    
    @Inject FiduciaryMapper mapper;
    @Inject EntityManager em;
    
    @Override
    public Uni<FiduciaryTransaction> save(FiduciaryTransaction tx) {
        FiduciaryEntity entity = mapper.toEntity(tx);
        
        return Uni.createFrom().item(entity)
            .onItem().transform(e -> {
                em.persist(e);
                return e;
            })
            .onItem().transform(mapper::toDomain);
    }
}
```

#### REST Adapter

**FiduciaryResource.java**

```java
@Path("/fiduciary")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class FiduciaryResource {
    
    @Inject CreateFiduciaryUseCase createUseCase;
    
    @POST
    @Blocking
    public Response create(CreateFiduciaryCommand command) {
        return createUseCase.execute(command);
    }
}
```

#### Messaging Adapter

**KafkaMessageBrokerAdapter.java**

```java
@ApplicationScoped
public class KafkaMessageBrokerAdapter implements MessageBrokerPort {
    
    @Inject
    @Channel("fiduciaria-success-out")
    Emitter<FiduciaryTransactionCreatedEvent> successEmitter;
    
    private Map<String, Emitter<?>> emitterMap = new HashMap<>();
    
    @PostConstruct
    public void init() {
        emitterMap.put("fiduciaria-success-out", successEmitter);
    }
    
    @Override
    public <T> void publish(String topic, T event) {
        Emitter<Object> emitter = (Emitter<Object>) emitterMap.get(topic);
        emitter.send(event);
    }
}
```

---

## 6. ¿Por qué DOS Mappers?

### Comparación

| Aspecto | FiduciaryApplicationMapper | FiduciaryMapper |
|---------|----------------------------|-----------------|
| **Capa** | Application | Infrastructure |
| **Propósito** | Domain ↔ DTO | Domain ↔ Entity |
| **Transformación** | ✅ **SÍ** (`fullCustomerName`) | ❌ **NO** (1:1) |
| **Cuándo** | Al exponer API/Eventos | Al persistir en BD |
| **Ejemplo** | `fullCustomerName = getFullCustomerName()` | `firstName → firstName` |

### ¿Por qué NO un solo mapper?

```java
// ❌ SI USÁRAMOS UN SOLO MAPPER
@Mapper
public interface UnifiedMapper {
    
    // Problem: DTO con fullCustomerName
    FiduciaryDto toDto(FiduciaryTransaction tx);
    
    // Problem: Entity SIN fullCustomerName
    // No podemos mapear fullCustomerName a Entity
    FiduciaryEntity toEntity(FiduciaryTransaction tx);
}
```

**Problema**: DTO y Entity tienen estructuras DIFERENTES

### Solución: Dos Mappers

```java
// ✅ APPLICATION MAPPER (con transformación)
@Mapper
public interface FiduciaryApplicationMapper {
    @Mapping(target = "fullCustomerName", 
             expression = "java(tx.getFullCustomerName())")
    FiduciaryDto toDto(FiduciaryTransaction tx);
}

// ✅ INFRASTRUCTURE MAPPER (sin transformación)
@Mapper
public interface FiduciaryMapper {
    FiduciaryEntity toEntity(FiduciaryTransaction tx);
    FiduciaryTransaction toDomain(FiduciaryEntity entity);
}
```

**Beneficio**: Cada mapper se enfoca en su responsabilidad

---

## 7. Cómo Usar

### Iniciar Aplicación

```bash
./dev.sh
# o
./mvnw quarkus:dev
```

### Crear Transacción

```bash
curl -X POST http://localhost:8080/fiduciary \
  -H "Content-Type: application/json" \
  -d '{
    "F01100": "Carlos",
    "F01200": "Rodríguez",
    "F01300": 350000.00,
    "F01400": "PENSION_FUND",
    "F01500": "ACC111222",
    "F01600": "INV333"
  }' | jq
```

**Respuesta:**

```json
{
  "id": 1,
  "transactionId": "uuid-generado",
  "firstName": "Carlos",
  "lastName": "Rodríguez",
  "fullCustomerName": "Carlos Rodríguez",  ← ⭐ ETL
  "amount": 350000.0,
  "transactionType": "PENSION_FUND",
  "accountNumber": "ACC111222",
  "investmentId": "INV333",
  "status": "SUCCESS"
}
```

### Consultar Transacción

```bash
curl http://localhost:8080/fiduciary/1 | jq
```

### Verificar Logs de Kafka

```log
INFO Publishing event to Kafka topic: fiduciaria-success-out
Event payload: {
  "transactionId": "uuid",
  "fullCustomerName": "Carlos Rodríguez",  ← Transformado
  "amount": 350000.0,
  "status": "SUCCESS"
}
```

---

## 8. Preguntas Frecuentes

### ❓ ¿Por qué NO guardar `fullCustomerName` en BD?

**Respuesta**:
- ✅ **Normalización**: firstName + lastName son la fuente única
- ✅ **Espacio**: Evita duplicación de datos
- ✅ **Flexibilidad**: Si cambia la regla, solo actualizas el getter

### ❓ ¿Dónde va la lógica de transformación?

**Respuesta**: En el **Domain Model** (`getFullCustomerName()`)

**Razón**: Es lógica de negocio (combinar nombres es una regla de negocio)

### ❓ ¿Puedo cambiar de H2 a PostgreSQL?

**Respuesta**: ✅ Sí, solo cambias Infrastructure

```java
// Nuevo adapter
@ApplicationScoped
public class FiduciaryRepositoryPostgres implements FiduciaryRepositoryPort {
    // Implementación PostgreSQL
}
```

**Domain y Application NO cambian**

### ❓ ¿Puedo añadir un endpoint GraphQL?

**Respuesta**: ✅ Sí, creas nuevo adapter

```java
@GraphQLApi
public class FiduciaryGraphQLResource {
    @Inject CreateFiduciaryUseCase useCase;
    
    @Mutation
    public FiduciaryDto create(CreateFiduciaryCommand cmd) {
        return useCase.execute(cmd);
    }
}
```

**Domain y Application se reutilizan**

### ❓ ¿Cómo testeo sin BD?

**Respuesta**: Mockear el Port

```java
@Test
public void testCreateFiduciary() {
    // Mock
    FiduciaryRepositoryPort mockRepo = Mockito.mock(FiduciaryRepositoryPort.class);
    when(mockRepo.save(any())).thenReturn(Uni.createFrom().item(transaction));
    
    // Test
    CreateFiduciaryUseCase useCase = new CreateFiduciaryUseCase(mockRepo, ...);
    Response response = useCase.execute(command);
    
    assertEquals(201, response.getStatus());
}
```

**No necesitas BD, Kafka, ni HTTP**

---

## 🎯 Resumen

### Lo Aprendido

1. ✅ **Arquitectura Hexagonal** separa negocio de tecnología
2. ✅ **Domain** no depende de NADA
3. ✅ **Ports** definen contratos, **Adapters** los implementan
4. ✅ **ETL** se hace en Application Mapper llamando métodos de Domain
5. ✅ **Dos mappers**: Application (con transformación) vs Infrastructure (sin transformación)
6. ✅ **Testeable**: Mockear ports para probar sin infraestructura
7. ✅ **Flexible**: Cambiar adapters sin tocar Domain

### Patrón Clave

```
Input (Command) 
    ↓
Domain (lógica pura + transformación definida)
    ↓
Persistence (campos atómicos - normalización)
    ↓
Output (DTO con transformación aplicada)
```

**La arquitectura hexagonal NO es complejidad, es INVERSIÓN en mantenibilidad** 🚀
