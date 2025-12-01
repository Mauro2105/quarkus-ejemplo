# ❓ PREGUNTAS Y RESPUESTAS - ARQUITECTURA HEXAGONAL

## 🔍 TUS PREGUNTAS RESPONDIDAS

---

## 1️⃣ ¿Mi arquitectura hexagonal está bien o no?

### ✅ **RESPUESTA: SÍ, ESTÁ CORRECTA**

Tu proyecto tiene:
- ✅ **Separación de capas correcta**: Domain → Application → Infrastructure
- ✅ **Dirección de dependencias correcta**: Infrastructure depende de Application depende de Domain
- ✅ **Ports & Adapters**: Interfaces en Domain, implementaciones en Infrastructure
- ✅ **Domain independiente**: No tiene dependencias de frameworks

### Pequeñas mejoras realizadas:
- ✅ KafkaMessageBrokerAdapter ahora es genérico y reutilizable
- ✅ Mejor separación entre Commands y DTOs

---

## 2️⃣ ¿Para qué sirve `domain/event`?

### 📨 **EVENTS: Hechos del Pasado**

**Qué son:**
- Representan algo que YA OCURRIÓ en el sistema
- Son **inmutables** (no cambian después de crearse)
- Se escriben en **tiempo pasado**

**Ejemplos:**
```java
UserCreatedEvent          → "Un usuario fue creado"
ProductCreatedEvent       → "Un producto fue creado"
StratusTransactionCreatedEvent → "Una transacción fue procesada"
```

**Cuándo usarlos:**
- ✅ Publicar a Kafka/RabbitMQ
- ✅ Notificar a otros microservicios
- ✅ Event Sourcing
- ✅ Auditoría
- ✅ Comunicación asíncrona

**Diferencia con Commands:**
| Aspecto | Event | Command |
|---------|-------|---------|
| Tiempo | Pasado ("ocurrió") | Futuro ("haz esto") |
| Puede fallar | NO (ya pasó) | SÍ (puede rechazarse) |
| Propósito | Notificar | Solicitar acción |

---

## 3️⃣ ¿Para qué sirve `application/dto`?

### 📦 **DTOs: Data Transfer Objects**

**Qué son:**
- Objetos simples para transferir datos entre capas
- Usados para **respuestas de API** (OUTPUT)
- NO contienen lógica de negocio

**Ejemplos:**
```java
UserDto          → Respuesta GET /users
ProductDto       → Respuesta GET /products
StratusDto       → Respuesta GET /stratus
```

**Cuándo usarlos:**
- ✅ Devolver datos al cliente HTTP
- ✅ Presentación de datos (JSON/XML)
- ✅ Exponer solo campos necesarios
- ✅ Separar API de dominio

**Por qué NO usar directamente Domain Models:**
```java
// ❌ MAL: Exponer dominio directamente
@GET
public User getUser() { ... }  // Cliente depende de User

// ✅ BIEN: Usar DTOs
@GET
public UserDto getUser() { ... }  // Cliente depende de UserDto
```

**Beneficio:** Si cambias `User` (dominio), no afectas a los clientes.

---

## 4️⃣ ¿DTO es lo mismo que Command?

### ❌ **NO, SON DIFERENTES**

| Aspecto | Command | DTO |
|---------|---------|-----|
| **Dirección** | Cliente → Sistema (INPUT) | Sistema → Cliente (OUTPUT) |
| **Propósito** | Solicitar cambio de estado | Presentar datos |
| **Ejemplo** | `CreateUserCommand` | `UserDto` |
| **Contiene** | Datos para crear/modificar | Datos para mostrar |
| **Puede tener** | Validaciones, lógica de conversión | Solo getters/setters |

**Ejemplo de flujo:**
```
1. Cliente envía datos
   ↓
2. CreateUserCommand (INPUT) → "Crea este usuario"
   ↓
3. Se procesa en UseCase
   ↓
4. Se guarda User (Domain)
   ↓
5. UserDto (OUTPUT) → "Usuario creado exitosamente"
   ↓
6. Cliente recibe respuesta
```

---

## 5️⃣ ¿Para qué sirve `application/commands`?

### 🎯 **COMMANDS: Intenciones de Acción**

**Qué son:**
- Peticiones para CAMBIAR el estado del sistema
- Imperativos (órdenes)
- Tiempo **futuro** ("haz esto")

**Ejemplos:**
```java
CreateUserCommand    → "Crea un usuario con estos datos"
UpdateUserCommand    → "Actualiza este usuario"
DeleteProductCommand → "Elimina este producto"
CreateStratusCommand → "Procesa esta transacción"
```

**Cuándo usarlos:**
- ✅ Entrada a los Use Cases
- ✅ Validar datos de entrada
- ✅ Encapsular intención del usuario
- ✅ Separar contrato API de dominio

**Estructura típica:**
```java
public class CreateUserCommand {
    private String name;
    private String email;
    
    // Constructor, getters, validaciones
}
```

**Ventajas:**
- ✅ Validaciones centralizadas
- ✅ Cambiar API sin afectar dominio
- ✅ Documentación clara de intenciones
- ✅ Facilita testing

---

## 6️⃣ ¿Para qué sirve el Mapper de Application?

### 🔄 **APPLICATION MAPPER: DTO ↔ Domain**

**Propósito:**
Convertir entre la capa de presentación (DTOs) y el dominio.

**Ejemplo:**
```java
@Mapper(componentModel = "jakarta")
public interface UserApplicationMapper {
    UserDto toDto(User user);        // Domain → DTO
    User toDomain(UserDto dto);      // DTO → Domain
}
```

**Por qué es necesario:**
1. **Aislar el dominio** de cambios en la API
2. **Diferentes estructuras**:
   - DTO puede tener más/menos campos
   - DTO puede aplanar jerarquías
   - DTO puede formatear datos

**Ejemplo práctico:**
```java
// Domain: User
class User {
    Long id;
    String fullName;
    Address address;
}

// DTO: UserDto (simplificado)
class UserDto {
    Long id;
    String name;
    String city;  // ← Extraído de address.city
}
```

---

## 7️⃣ ¿Para qué sirve el Mapper de Infrastructure?

### 🔄 **INFRASTRUCTURE MAPPER: Entity ↔ Domain**

**Propósito:**
Convertir entre la base de datos (JPA Entities) y el dominio.

**Ejemplo:**
```java
@Mapper(componentModel = "jakarta")
public interface UserMapper {
    User toDomain(UserEntity entity);    // Entity → Domain
    UserEntity toEntity(User domain);    // Domain → Entity
}
```

**Por qué es necesario:**
1. **Aislar el dominio** de la tecnología de BD
2. **Diferentes anotaciones**:
   - Entity tiene `@Entity`, `@Id`, `@Column`
   - Domain es POJO puro sin anotaciones
3. **Libertad para cambiar BD** sin afectar dominio

**Ejemplo:**
```java
// Domain: User (puro Java)
class User {
    private Long id;
    private String name;
}

// Infrastructure: UserEntity (con JPA)
@Entity
@Table(name = "users")
class UserEntity {
    @Id
    @GeneratedValue
    public Long id;
    
    @Column(name = "user_name")
    public String name;
}
```

---

## 8️⃣ ¿Cuál es la diferencia entre los 2 Mappers?

### 📊 **COMPARACIÓN**

| Aspecto | Application Mapper | Infrastructure Mapper |
|---------|-------------------|----------------------|
| **Conversión** | DTO ↔ Domain | Entity ↔ Domain |
| **Capa** | Application | Infrastructure |
| **Propósito** | Aislar API de dominio | Aislar BD de dominio |
| **Ejemplo** | `UserDto` ↔ `User` | `UserEntity` ↔ `User` |
| **Usado en** | Controllers/Resources | Repositories |

**Flujo completo:**
```
Cliente HTTP
    ↓
UserDto (API)
    ↓ ApplicationMapper
User (Domain)
    ↓ InfrastructureMapper
UserEntity (DB)
    ↓
Base de Datos
```

---

## 9️⃣ ¿Cuándo usar Events?

### 📅 **CASOS DE USO DE EVENTS**

**✅ USA EVENTS CUANDO:**
1. Necesitas **notificar a otros sistemas** (Kafka, RabbitMQ)
2. Quieres **desacoplar componentes** (comunicación asíncrona)
3. Implementas **Event Sourcing**
4. Necesitas **auditoría** de cambios
5. Tienes **microservicios** que deben reaccionar

**Ejemplo en tu proyecto:**
```java
// En CreateUserUseCase
userService.save(user)
    .onItem().call(savedUser -> 
        messageBrokerPort.sendMessage(
            "users-out", 
            new UserCreatedEvent(...)  // ← EVENT
        )
    );
```

**❌ NO uses Events cuando:**
- Solo necesitas persistir datos
- Es comunicación síncrona
- No hay otros sistemas interesados

---

## 🔟 ¿Cómo reutilizar el adaptador de Kafka?

### ♻️ **KAFKA GENÉRICO - YA IMPLEMENTADO**

**Antes (hardcoded):**
```java
@Inject
public KafkaMessageBrokerAdapter(
    @Channel("users-out") Emitter<Object> userEmitter) {
    emitters.put("users-out", userEmitter);
}
```

**Ahora (genérico):**
```java
@Inject
public KafkaMessageBrokerAdapter(
    @Channel("users-out") Emitter<Object> userEmitter,
    @Channel("stratus-success-out") Emitter<Object> stratusSuccessEmitter,
    @Channel("stratus-failed-out") Emitter<Object> stratusFailedEmitter) {
    
    emitters.put("users-out", userEmitter);
    emitters.put("stratus-success-out", stratusSuccessEmitter);
    emitters.put("stratus-failed-out", stratusFailedEmitter);
}
```

**Para agregar NUEVO canal:**

**1. Configurar en `application.properties`:**
```properties
mp.messaging.outgoing.pedidos-out.connector=smallrye-kafka
mp.messaging.outgoing.pedidos-out.topic=pedidos-topic
mp.messaging.outgoing.pedidos-out.value.serializer=io.quarkus.kafka.client.serialization.ObjectMapperSerializer
```

**2. Inyectar en constructor:**
```java
@Inject
public KafkaMessageBrokerAdapter(
    @Channel("users-out") Emitter<Object> userEmitter,
    @Channel("stratus-success-out") Emitter<Object> stratusSuccessEmitter,
    @Channel("stratus-failed-out") Emitter<Object> stratusFailedEmitter,
    @Channel("pedidos-out") Emitter<Object> pedidosEmitter) { // ← NUEVO
    
    emitters.put("users-out", userEmitter);
    emitters.put("stratus-success-out", stratusSuccessEmitter);
    emitters.put("stratus-failed-out", stratusFailedEmitter);
    emitters.put("pedidos-out", pedidosEmitter); // ← NUEVO
}
```

**3. Usar desde cualquier Use Case:**
```java
messageBrokerPort.sendMessage("pedidos-out", pedidoCreatedEvent);
```

**✅ Tipo dinámico (Object):** Acepta cualquier tipo de evento.

---

## 🎯 RESUMEN DE CONCEPTOS

```
┌──────────────────────────────────────────────────────────┐
│                    FLUJO COMPLETO                         │
└──────────────────────────────────────────────────────────┘

1. Cliente envía REQUEST
   ↓
2. COMMAND (CreateUserCommand) → "Crea este usuario"
   ↓
3. USE CASE procesa
   ↓
4. DOMAIN MODEL (User) → Lógica de negocio
   ↓
5. ENTITY (UserEntity) → Guarda en BD
   ↓
6. EVENT (UserCreatedEvent) → Publica a Kafka
   ↓
7. DTO (UserDto) → RESPONSE al cliente


MAPPERS:
- ApplicationMapper: DTO ↔ Domain
- InfrastructureMapper: Entity ↔ Domain
```

---

## ✅ CONCLUSIÓN

Has aprendido:
- ✅ Arquitectura Hexagonal está correcta
- ✅ Diferencia entre Commands, DTOs y Events
- ✅ Para qué sirven los 2 tipos de Mappers
- ✅ Cuándo usar Events
- ✅ Cómo hacer Kafka reutilizable y genérico

**Todo implementado y funcionando! 🚀**
