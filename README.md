# Quarkus - Ejemplo de Arquitectura Hexagonal

Proyecto de ejemplo que implementa **Arquitectura Hexagonal (Ports & Adapters)** con Quarkus, demostrando:
- 🏛️ Separación en capas (Domain, Application, Infrastructure)
- ⚡ Programación Reactiva vs Bloqueante
- 🔄 Transformaciones ETL
- 📨 Integración con Kafka
- 🗄️ Persistencia con JPA/Hibernate

> 💡 **Demo rápida**: Ejecuta `./scripts/demo.sh` para ver una introducción al proyecto

## 🚀 Inicio Rápido

### Ejecutar en modo desarrollo

```bash
# Opción 1: Con carga automática de variables de entorno
./scripts/dev.sh

# Opción 2: Tradicional
./mvnw quarkus:dev
```

Accede a:
- **API**: http://localhost:8080
- **Dev UI**: http://localhost:8080/q/dev/

### Probar los endpoints

```bash
# Banking (Reactive vs Blocking)
./scripts/test-banking-single.sh
./scripts/test-banking-load.sh

# Fiduciaria (Arquitectura Hexagonal + ETL)
curl -X POST http://localhost:8080/fiduciary \
  -H "Content-Type: application/json" \
  -d '{
    "F01100": "Juan",
    "F01200": "Pérez",
    "F01300": 250000.00,
    "F01400": "PENSION_FUND",
    "F01500": "ACC123",
    "F01600": "INV456"
  }' | jq
```

## 📚 Documentación

Toda la documentación está en [`docs/`](./docs/):

- **[GUIA_FIDUCIARIA_COMPLETA.md](./docs/GUIA_FIDUCIARIA_COMPLETA.md)** ⭐ - Arquitectura Hexagonal completa con ETL
- **[BANKING_REACTIVE_VS_BLOCKING.md](./docs/BANKING_REACTIVE_VS_BLOCKING.md)** ⭐ - Reactive vs Blocking explicado
- **[Ver índice completo](./docs/README.md)**

## 🧪 Scripts

Scripts de testing y desarrollo en [`scripts/`](./scripts/):

```bash
scripts/dev.sh                    # Desarrollo con .env
scripts/test-banking-single.sh    # Test individual Banking
scripts/test-banking-load.sh      # Test de carga Banking
scripts/test-stratus-api.sh       # Test API Stratus
```

## 🏗️ Estructura del Proyecto

```
src/main/java/org/acme/
├── domain/              # Lógica de negocio PURA
│   ├── model/          # Entidades de dominio
│   ├── port/           # Interfaces (contratos)
│   └── service/        # Servicios de dominio
├── application/         # Casos de uso
│   ├── commands/       # Input (Commands)
│   ├── dto/            # Output (DTOs)
│   ├── mapper/         # Domain ↔ DTO
│   └── usecase/        # Orquestación
└── infrastructure/      # Adaptadores
    └── adapter/
        ├── persistence/  # JPA/DB
        ├── rest/         # JAX-RS
        └── messaging/    # Kafka
```

## 📦 Implementaciones

### 1. Stratus
- Transacciones básicas con arquitectura hexagonal
- Kafka integration

### 2. Fiduciaria ⭐
- **Arquitectura Hexagonal completa**
- **Transformación ETL**: `firstName + lastName → fullCustomerName`
- Dos mappers: Application (con transformación) vs Infrastructure (sin transformación)
- [Ver documentación completa](./docs/GUIA_FIDUCIARIA_COMPLETA.md)

### 3. Banking ⭐
- **Reactive** (`/banking/reactive`): Non-blocking con Uni<>
- **Blocking** (`/banking/blocking`): Tradicional con Thread.sleep()
- Logging detallado de threads para visualizar diferencias
- [Ver documentación completa](./docs/BANKING_REACTIVE_VS_BLOCKING.md)

## 🔧 Tecnologías

- **Quarkus 3.2.9.Final** - Framework reactivo
- **Mutiny** - Programación reactiva (Uni<>)
- **Hibernate ORM + Panache** - Persistencia
- **H2 Database** - BD en memoria
- **SmallRye Reactive Messaging** - Kafka
- **MapStruct** - Mapeo de objetos
- **JAX-RS** - REST endpoints

## ⚙️ Configuración

Variables de entorno en `.env`:

```bash
KAFKA_BOOTSTRAP_SERVERS=your-kafka-server:9092
KAFKA_SASL_JAAS_CONFIG=...
KAFKA_API_KEY=...
KAFKA_API_SECRET=...
```

## 🧪 Testing

```bash
# Compilar
./mvnw clean compile

# Tests unitarios
./mvnw test

# Pruebas de integración
./mvnw verify
```

## 📖 Más Información sobre Quarkus

If you want to learn more about Quarkus, please visit its website: <https://quarkus.io/>.

## 📦 Packaging and Running

### Modo desarrollo

```bash
./scripts/dev.sh
```

### Empaquetar aplicación

The application can be packaged using:

```shell script
./mvnw package
```

It produces the `quarkus-run.jar` file in the `target/quarkus-app/` directory.
Be aware that it’s not an _über-jar_ as the dependencies are copied into the `target/quarkus-app/lib/` directory.

The application is now runnable using `java -jar target/quarkus-app/quarkus-run.jar`.

If you want to build an _über-jar_, execute the following command:

```shell script
./mvnw package -Dquarkus.package.jar.type=uber-jar
```

The application, packaged as an _über-jar_, is now runnable using `java -jar target/*-runner.jar`.

## Creating a native executable

You can create a native executable using:

```shell script
./mvnw package -Dnative
```

Or, if you don't have GraalVM installed, you can run the native executable build in a container using:

```shell script
./mvnw package -Dnative -Dquarkus.native.container-build=true
```

You can then execute your native executable with: `./target/code-with-quarkus-1.0.0-SNAPSHOT-runner`

If you want to learn more about building native executables, please consult <https://quarkus.io/guides/maven-tooling>.

## Provided Code

### REST

Easily start your REST Web Services

[Related guide section...](https://quarkus.io/guides/getting-started-reactive#reactive-jax-rs-resources)


# Analizar y buscar como optimizar los procesos para la hora de obtener los datos de las multiples fuentes

# Tener ejemplos de transformacion de data (ETL) como por ejemplo recibir multiples y combinarlos antes de la salida

# Tener ejemplos de que en caso de que de una fuente se reciba multiples datos estos puedan ser manejados por multiples hilos al tiempo

# Buscar @Blocking, @Asynchronous, https://chatgpt.com/share/6928b3c8-9f9c-8004-a988-a8fcff058339

# Profundizar en la arquitectura hexagonal y mejorar el proceso. Y como se hace para manejar casos reutilizables

# Reutilizar caso de envio a kafka confluent de users para otros topicos o casos

# Hacer ejemplo de quarkus reactivo y revisar que si este haciendo en el mismo hilos varios request