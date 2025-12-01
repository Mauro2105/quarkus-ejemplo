# 🎯 ARQUITECTURA HEXAGONAL - GUÍA COMPLETA

## ✅ VALIDACIÓN DE TU ARQUITECTURA

Tu proyecto **SÍ está usando correctamente** la Arquitectura Hexagonal. Las capas están bien separadas:

```
Domain (núcleo)  ←  Application  ←  Infrastructure
```

---

## 📚 CONCEPTOS FUNDAMENTALES

### 🔷 **1. DOMAIN LAYER (Capa de Dominio)**

#### **Domain Models** (`domain/model/`)
- **Qué son**: El corazón del negocio, entidades puras sin dependencias externas
- **Ejemplo**: `User`, `Product`, `StratusTransaction`
- **Regla de oro**: NO deben depender de nada (ni BD, ni frameworks)

#### **Domain Events** (`domain/event/`)
- **Qué son**: Hechos que YA OCURRIERON en el dominio
- **Cuándo usarlos**: Para comunicar cambios a otros sistemas (Kafka, microservicios)
- **Ejemplos**:
  - ✅ `UserCreatedEvent` → "Un usuario fue creado"
  - ✅ `StratusTransactionCreatedEvent` → "Una transacción fue procesada"
- **Características**:
  - Tiempo pasado
  - Inmutables
  - Contienen toda la información del evento

#### **Domain Ports** (`domain/port/`)
- **Qué son**: Interfaces que definen contratos (abstracción)
- **Tipos**:
  - **Inbound Ports**: Servicios que ofrece el dominio (ej: `UserService`)
  - **Outbound Ports**: Servicios que el dominio necesita (ej: `UserRepositoryPort`, `MessageBrokerPort`)
- **Regla**: Solo interfaces, las implementaciones están en Infrastructure

#### **Domain Services** (`domain/service/`)
- **Qué son**: Lógica de negocio que no pertenece a una entidad específica
- **Ejemplo**: `StratusService.determineKafkaTopic()` → Lógica para decidir el tópico según status

---

### 🔷 **2. APPLICATION LAYER (Capa de Aplicación)**

#### **Commands** (`application/commands/`)
- **Qué son**: Intenciones de CAMBIAR el estado (imperativos, tiempo futuro)
- **Cuándo usarlos**: Como entrada a los Use Cases desde API REST
- **Ejemplos**:
  - ✅ `CreateUserCommand` → "Quiero crear un usuario"
  - ✅ `CreateStratusCommand` → "Quiero procesar una transacción"
- **Diferencia con Events**:
  - **Command**: "Haz esto" (puede fallar)
  - **Event**: "Esto ya pasó" (es un hecho)

#### **DTOs** (`application/dto/`)
- **Qué son**: Data Transfer Objects para comunicación con clientes externos
- **Cuándo usarlos**: Como respuesta de APIs REST
- **Ejemplos**: `UserDto`, `StratusDto`
- **Diferencia con Commands**:
  - **DTOs**: Respuestas (OUTPUT) → Lo que devuelves al cliente
  - **Commands**: Peticiones (INPUT) → Lo que recibes del cliente

#### **Use Cases** (`application/usecase/`)
- **Qué son**: Orquestadores que coordinan la lógica de negocio
- **Responsabilidades**:
  1. Recibir un Command
  2. Ejecutar lógica de dominio
  3. Guardar en BD (a través de ports)
  4. Publicar eventos (Kafka)
- **Ejemplo**:
```java
CreateStratusUseCase:
1. Recibe CreateStratusCommand
2. Crea StratusTransaction (dominio)
3. Guarda en BD → stratusService.save()
4. Publica evento → messageBrokerPort.sendMessage()
```

#### **Application Mappers** (`application/mapper/`)
- **Qué hacen**: Convierten entre **DTO ↔ Domain Model**
- **Por qué**: Aislar el dominio de cambios en la API
- **Ejemplo**: `StratusApplicationMapper`: `StratusTransaction` ↔ `StratusDto`

---

### 🔷 **3. INFRASTRUCTURE LAYER (Capa de Infraestructura)**

#### **Persistence Adapters** (`infrastructure/adapter/persistence/`)
- **Entity**: Modelo de JPA/Hibernate para la BD
- **Mapper**: Convierte **Entity ↔ Domain Model**
- **Repository**: Implementa el port del dominio

**Ejemplo Stratus**:
- `StratusEntity` → Tabla en H2
- `StratusMapper` → Convierte entre `StratusEntity` ↔ `StratusTransaction`
- `StratusRepositoryReactive` → Implementa `StratusRepositoryPort`

#### **REST Adapters** (`infrastructure/adapter/rest/`)
- **Qué hacen**: Exponen endpoints HTTP
- **Responsabilidad**: Recibir requests, delegar a Use Cases, devolver responses
- **Ejemplo**: `StratusResource` → POST `/stratus`

#### **Messaging Adapters** (`infrastructure/adapter/`)
- **Qué hacen**: Integración con sistemas externos (Kafka, RabbitMQ)
- **Ejemplo**: `KafkaMessageBrokerAdapter` → Implementa `MessageBrokerPort`

---

## 🚀 CASO STRATUS IMPLEMENTADO

### **Flujo Completo**:

```
1. Cliente HTTP POST → /stratus (JSON con 100+ campos)
   ↓
2. StratusResource recibe Map<String, Object>
   ↓
3. Crea CreateStratusCommand (extrae campos clave)
   ↓
4. CreateStratusUseCase procesa:
   - Crea StratusTransaction (dominio)
   - Guarda en H2 → StratusService.save()
   - Determina tópico según status
   ↓
5. Publica evento a Kafka:
   - status = "SUCCESS" → topic "stratus-success"
   - status = "FAILURE" → topic "stratus-failed"
   ↓
6. Retorna StratusDto al cliente
```

### **Características**:
✅ **Reactivo**: Todo usa `Uni<>` de Mutiny  
✅ **Arquitectura Hexagonal**: Capas bien separadas  
✅ **Kafka Dinámico**: Tópico según status  
✅ **Persistencia H2**: Transacciones guardadas  
✅ **Mappers**: 2 niveles (Application + Infrastructure)  

---

## 🔄 KAFKA GENÉRICO Y REUTILIZABLE

### **Antes** (Hardcoded):
```java
@Inject
public KafkaMessageBrokerAdapter(@Channel("users-out") Emitter<Object> userEmitter) {
    emitters.put("users-out", userEmitter);
}
```

### **Ahora** (Genérico):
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

### **Para agregar nuevos tópicos**:
1. **Configurar en `application.properties`**:
```properties
mp.messaging.outgoing.nuevo-topico.connector=smallrye-kafka
mp.messaging.outgoing.nuevo-topico.topic=nombre-del-topic
mp.messaging.outgoing.nuevo-topico.value.serializer=io.quarkus.kafka.client.serialization.ObjectMapperSerializer
```

2. **Inyectar en KafkaMessageBrokerAdapter**:
```java
@Channel("nuevo-topico") Emitter<Object> nuevoEmitter
emitters.put("nuevo-topico", nuevoEmitter);
```

3. **Usar desde cualquier Use Case**:
```java
messageBrokerPort.sendMessage("nuevo-topico", evento);
```

---

## 🎯 RESUMEN DE CUÁNDO USAR CADA COSA

| Componente | Cuándo Usarlo | Ejemplo |
|------------|---------------|---------|
| **Command** | Entrada desde API (intención) | `CreateStratusCommand` |
| **DTO** | Salida hacia API (respuesta) | `StratusDto` |
| **Event** | Publicar a Kafka (hecho del pasado) | `StratusTransactionCreatedEvent` |
| **Domain Model** | Lógica de negocio pura | `StratusTransaction` |
| **Use Case** | Orquestar flujo de negocio | `CreateStratusUseCase` |
| **Port** | Definir contratos (interfaces) | `StratusRepositoryPort` |
| **Adapter** | Implementar puertos | `StratusRepositoryReactive` |
| **Application Mapper** | DTO ↔ Domain | `StratusApplicationMapper` |
| **Infrastructure Mapper** | Entity ↔ Domain | `StratusMapper` |

---

## 📊 ENDPOINTS DISPONIBLES

### **Stratus API**:
```bash
# Crear transacción
POST /stratus
Body: { "C07549": 200, "status": "SUCCESS", ... }

# Listar todas
GET /stratus

# Obtener por ID
GET /stratus/{id}

# Filtrar por status
GET /stratus/status/SUCCESS
GET /stratus/status/FAILURE
```

---

## ✅ VALIDACIÓN FINAL

Tu arquitectura está **CORRECTA** y ahora:
1. ✅ Kafka es genérico y reutilizable
2. ✅ Stratus implementa toda la arquitectura hexagonal
3. ✅ Usa programación reactiva (Uni)
4. ✅ Enruta mensajes según status
5. ✅ Persiste en H2
6. ✅ Separa Commands, DTOs y Events correctamente

🎉 **¡Todo listo para producción!**
