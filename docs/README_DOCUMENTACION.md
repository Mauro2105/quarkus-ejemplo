# 📖 ÍNDICE DE DOCUMENTACIÓN

## 📚 Guías Disponibles

Este proyecto incluye documentación completa sobre Arquitectura Hexagonal con Quarkus.

---

## 📄 DOCUMENTOS PRINCIPALES

### 1. **PREGUNTAS_RESPONDIDAS.md** ⭐ COMIENZA AQUÍ
**Tema:** Respuestas a todas tus preguntas sobre arquitectura hexagonal

**Contenido:**
- ¿Mi arquitectura está bien?
- ¿Para qué sirven Events, DTOs, Commands?
- ¿Cuál es la diferencia entre Application y Infrastructure Mappers?
- ¿Cuándo usar cada componente?
- ¿Cómo reutilizar el adaptador de Kafka?

**Lee primero este documento** 👈

---

### 2. **ARQUITECTURA_HEXAGONAL.md**
**Tema:** Guía completa de conceptos y buenas prácticas

**Contenido:**
- Validación de arquitectura
- Conceptos fundamentales (Domain, Application, Infrastructure)
- Explicación de Events, Commands, DTOs, Mappers
- Cuándo usar cada componente
- Kafka genérico y reutilizable
- Tabla de resumen

---

### 3. **STRATUS_USE_CASE.md**
**Tema:** Caso de uso completo implementado

**Contenido:**
- Descripción del sistema Stratus
- Arquitectura implementada
- Flujo de procesamiento
- Estructura de archivos
- Endpoints REST disponibles
- Configuración de Kafka
- Ejemplos de uso
- Testing

---

### 4. **DIAGRAMA_ARQUITECTURA.md**
**Tema:** Diagramas visuales del sistema

**Contenido:**
- Flujo completo de procesamiento (diagrama ASCII)
- Capas y sus responsabilidades
- Mappers en 2 niveles
- Comparación Commands vs DTOs vs Events
- Kafka routing dinámico
- Dirección de dependencias

---

### 5. **RESUMEN_IMPLEMENTACION.md**
**Tema:** Checklist de tareas completadas

**Contenido:**
- Tareas realizadas
- Funcionalidades implementadas
- Documentación creada
- Cómo probar el sistema
- Configuración necesaria
- Próximos pasos

---

## 🛠️ ARCHIVOS TÉCNICOS

### **pom.xml**
Configuración de Maven con todas las dependencias:
- Quarkus 3.2.9
- Hibernate ORM
- H2 Database
- Kafka (SmallRye Reactive Messaging)
- MapStruct
- RESTEasy Reactive

### **application.properties**
Configuración de:
- Base de datos H2
- 3 canales Kafka (users, stratus-success, stratus-failed)
- Serialización JSON
- Autenticación Confluent Cloud

### **test-stratus-api.sh**
Script de pruebas automatizado con cURL:
- Crear transacción SUCCESS
- Crear transacción FAILURE
- Listar todas
- Filtrar por status
- Obtener por ID

---

## 🗂️ ESTRUCTURA DEL CÓDIGO

### **Domain Layer** (Núcleo del negocio)
```
domain/
├── model/            # Modelos de dominio (User, Product, StratusTransaction)
├── event/            # Eventos de dominio (UserCreatedEvent, etc.)
├── port/             # Interfaces (Ports)
│   ├── message/      # MessageBrokerPort
│   ├── user/         # UserRepositoryPort
│   ├── products/     # ProductRepositoryPort
│   └── stratus/      # StratusRepositoryPort
└── service/          # Servicios de dominio
    ├── user/         # UserService
    ├── products/     # PricingService
    └── stratus/      # StratusService
```

### **Application Layer** (Casos de uso)
```
application/
├── commands/         # Commands (CreateUserCommand, etc.)
├── dto/              # DTOs para respuestas (UserDto, etc.)
├── mapper/           # Mappers DTO ↔ Domain
└── usecase/          # Use Cases
    ├── user/         # CreateUserUseCase, GetUserUseCase, etc.
    ├── products/     # CreateProductUseCase, etc.
    └── stratus/      # CreateStratusUseCase, GetStratusUseCase
```

### **Infrastructure Layer** (Adaptadores)
```
infrastructure/
├── adapter/
│   ├── KafkaMessageBrokerAdapter.java  # Implementa MessageBrokerPort
│   ├── persistence/   # Repositorios (implementan RepositoryPorts)
│   │   ├── user/      # UserEntity, UserMapper, UserRepositoryReactive
│   │   ├── products/  # ProductEntity, ProductMapper, ProductRepositoryJpa
│   │   └── stratus/   # StratusEntity, StratusMapper, StratusRepositoryReactive
│   ├── rest/          # Controllers REST
│   │   ├── user/      # UserResource
│   │   ├── products/  # ProductResource
│   │   └── stratus/   # StratusResource
│   └── external/      # Adaptadores a APIs externas
├── config/            # Configuración
└── health/            # Health Checks
```

---

## 🎯 FLUJO DE LECTURA RECOMENDADO

### Para entender conceptos:
1. **PREGUNTAS_RESPONDIDAS.md** → Respuestas directas
2. **ARQUITECTURA_HEXAGONAL.md** → Conceptos en profundidad
3. **DIAGRAMA_ARQUITECTURA.md** → Visualización

### Para implementar:
1. **STRATUS_USE_CASE.md** → Caso de uso completo
2. **Revisar código en `src/main/java/org/acme/`**
3. **RESUMEN_IMPLEMENTACION.md** → Checklist

### Para probar:
1. **test-stratus-api.sh** → Ejecutar pruebas
2. **STRATUS_USE_CASE.md** → Ver endpoints disponibles

---

## 🔑 CONCEPTOS CLAVE (Quick Reference)

| Concepto | Qué es | Dónde está | Ejemplo |
|----------|--------|-----------|---------|
| **Command** | Entrada (INPUT) | `application/commands/` | `CreateStratusCommand` |
| **DTO** | Salida (OUTPUT) | `application/dto/` | `StratusDto` |
| **Event** | Notificación | `domain/event/` | `StratusTransactionCreatedEvent` |
| **Domain Model** | Lógica de negocio | `domain/model/` | `StratusTransaction` |
| **Port** | Interfaz (contrato) | `domain/port/` | `StratusRepositoryPort` |
| **Adapter** | Implementación | `infrastructure/adapter/` | `StratusRepositoryReactive` |
| **Use Case** | Orquestador | `application/usecase/` | `CreateStratusUseCase` |
| **Application Mapper** | DTO ↔ Domain | `application/mapper/` | `StratusApplicationMapper` |
| **Infrastructure Mapper** | Entity ↔ Domain | `infrastructure/.../persistence/` | `StratusMapper` |

---

## 📝 COMANDOS ÚTILES

### Compilar
```bash
./mvnw clean compile
```

### Ejecutar en modo desarrollo
```bash
./mvnw quarkus:dev
```

### Ejecutar tests
```bash
./test-stratus-api.sh
```

### Ver H2 Console
```
http://localhost:8080/h2-console
JDBC URL: jdbc:h2:mem:quarkus_db
User: sa
Password: sa
```

---

## 🎓 PARA APRENDER MÁS

### Arquitectura Hexagonal
- **ARQUITECTURA_HEXAGONAL.md** → Conceptos y ejemplos
- **DIAGRAMA_ARQUITECTURA.md** → Diagramas visuales

### Quarkus Reactive
- Documentación oficial: https://quarkus.io/guides/
- Mutiny: https://smallrye.io/smallrye-mutiny/

### Kafka
- SmallRye Reactive Messaging: https://smallrye.io/smallrye-reactive-messaging/

### MapStruct
- Documentación: https://mapstruct.org/

---

## ✅ CHECKLIST DE CONOCIMIENTOS

Después de leer la documentación, deberías saber:

- [ ] Qué es Arquitectura Hexagonal
- [ ] Diferencia entre Domain, Application, Infrastructure
- [ ] Para qué sirven Commands, DTOs y Events
- [ ] Cuándo usar Application vs Infrastructure Mappers
- [ ] Cómo agregar un nuevo canal de Kafka
- [ ] Cómo crear un nuevo caso de uso completo
- [ ] Cómo probar el sistema

---

## 📞 RESUMEN

**5 documentos principales:**
1. PREGUNTAS_RESPONDIDAS.md ⭐
2. ARQUITECTURA_HEXAGONAL.md
3. STRATUS_USE_CASE.md
4. DIAGRAMA_ARQUITECTURA.md
5. RESUMEN_IMPLEMENTACION.md

**+ 1 script de pruebas:**
- test-stratus-api.sh

**Todo listo para aprender y usar! 🚀**
