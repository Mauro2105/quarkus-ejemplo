# 📊 DIAGRAMA DE ARQUITECTURA HEXAGONAL - STRATUS

## Flujo Completo de Procesamiento

```
                    ┌──────────────────────────────────────────┐
                    │         CLIENTE EXTERNO (HTTP)           │
                    │                                          │
                    │  POST /stratus                           │
                    │  {                                       │
                    │    "C07500": "570022933155",            │
                    │    "C07503": 250000.0,                  │
                    │    "status": "SUCCESS",                 │
                    │    ... (100+ campos)                    │
                    │  }                                       │
                    └──────────────┬───────────────────────────┘
                                   │
                                   ▼
┌────────────────────────────────────────────────────────────────────┐
│                     INFRASTRUCTURE LAYER                            │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  StratusResource (REST Adapter)                              │  │
│  │  - Recibe Map<String, Object>                                │  │
│  │  - Crea CreateStratusCommand                                 │  │
│  │  - Delega a CreateStratusUseCase                             │  │
│  └──────────────┬───────────────────────────────────────────────┘  │
│                 │                                                   │
└─────────────────┼───────────────────────────────────────────────────┘
                  │
                  ▼
┌────────────────────────────────────────────────────────────────────┐
│                     APPLICATION LAYER                               │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  CreateStratusCommand (Input)                                │  │
│  │  - transactionId: String                                     │  │
│  │  - accountNumber: String                                     │  │
│  │  - amount: Double                                            │  │
│  │  - status: String                                            │  │
│  │  - rawData: Map<String, Object>                              │  │
│  └──────────────┬───────────────────────────────────────────────┘  │
│                 │                                                   │
│                 ▼                                                   │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  CreateStratusUseCase (Orchestrator)                         │  │
│  │  1. Crea StratusTransaction (domain model)                   │  │
│  │  2. Llama StratusService.save()                              │  │
│  │  3. Determina tópico según status                            │  │
│  │  4. Publica evento a Kafka                                   │  │
│  └──────────────┬───────────────────────────────────────────────┘  │
│                 │                                                   │
└─────────────────┼───────────────────────────────────────────────────┘
                  │
                  ▼
┌────────────────────────────────────────────────────────────────────┐
│                       DOMAIN LAYER (CORE)                           │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  StratusTransaction (Domain Model)                           │  │
│  │  - id: Long                                                  │  │
│  │  - transactionId: String                                     │  │
│  │  - accountNumber: String                                     │  │
│  │  - amount: Double                                            │  │
│  │  - status: String                                            │  │
│  │  - merchantName: String                                      │  │
│  │  - rawData: String (JSON)                                    │  │
│  │  - createdAt: LocalDateTime                                  │  │
│  │                                                              │  │
│  │  Métodos:                                                    │  │
│  │  + isSuccess(): boolean                                      │  │
│  │  + isFailure(): boolean                                      │  │
│  └──────────────┬───────────────────────────────────────────────┘  │
│                 │                                                   │
│                 ▼                                                   │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  StratusService (Domain Service)                             │  │
│  │  + save(transaction): Uni<StratusTransaction>                │  │
│  │  + findById(id): Uni<StratusTransaction>                     │  │
│  │  + findAll(): Uni<List<StratusTransaction>>                  │  │
│  │  + determineKafkaTopic(transaction): String                  │  │
│  │    → "stratus-success-out" si SUCCESS                        │  │
│  │    → "stratus-failed-out" si FAILURE                         │  │
│  └──────────────┬───────────────────────────────────────────────┘  │
│                 │                                                   │
│                 ▼                                                   │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │  PORTS (Interfaces)                                          │  │
│  │                                                              │  │
│  │  StratusRepositoryPort (Outbound)                            │  │
│  │  + save()                                                    │  │
│  │  + findById()                                                │  │
│  │  + findAll()                                                 │  │
│  │  + findByStatus()                                            │  │
│  │                                                              │  │
│  │  MessageBrokerPort (Outbound)                                │  │
│  │  + sendMessage(topic, payload): Uni<Void>                    │  │
│  └──────────────┬───────────────────────────────────────────────┘  │
│                 │                                                   │
└─────────────────┼───────────────────────────────────────────────────┘
                  │
                  ▼
┌────────────────────────────────────────────────────────────────────┐
│                     INFRASTRUCTURE LAYER                            │
│                                                                     │
│  ┌─────────────────────────┐    ┌──────────────────────────────┐  │
│  │  StratusRepositoryReact │    │  KafkaMessageBrokerAdapter   │  │
│  │  (Adapter → H2)         │    │  (Adapter → Kafka)           │  │
│  │                         │    │                              │  │
│  │  Implementa:            │    │  Implementa:                 │  │
│  │  StratusRepositoryPort  │    │  MessageBrokerPort           │  │
│  │                         │    │                              │  │
│  │  Usa:                   │    │  Emitters:                   │  │
│  │  - EntityManager        │    │  - users-out                 │  │
│  │  - StratusMapper        │    │  - stratus-success-out       │  │
│  │  - StratusEntity (JPA)  │    │  - stratus-failed-out        │  │
│  └──────────┬──────────────┘    └──────────────┬───────────────┘  │
│             │                                   │                  │
└─────────────┼───────────────────────────────────┼──────────────────┘
              │                                   │
              ▼                                   ▼
   ┌──────────────────┐              ┌──────────────────────────┐
   │  H2 DATABASE     │              │  KAFKA TOPICS            │
   │                  │              │                          │
   │  Table:          │              │  ✅ stratus-success      │
   │  stratus_trans-  │              │     (status=SUCCESS)     │
   │  actions         │              │                          │
   │                  │              │  ❌ stratus-failed       │
   │  Columns:        │              │     (status=FAILURE)     │
   │  - id            │              │                          │
   │  - transaction_id│              │  Event Published:        │
   │  - account_number│              │  StratusTransaction-     │
   │  - amount        │              │  CreatedEvent            │
   │  - merchant_name │              └──────────────────────────┘
   │  - source        │
   │  - status        │
   │  - raw_data      │
   │  - created_at    │
   └──────────────────┘


═══════════════════════════════════════════════════════════════════
                         MAPPERS (2 NIVELES)
═══════════════════════════════════════════════════════════════════

APPLICATION LAYER:
┌──────────────────────────────────────────────────────────────┐
│  StratusApplicationMapper (MapStruct)                        │
│                                                              │
│  StratusDto ◄─────────► StratusTransaction                   │
│  (API Layer)            (Domain Layer)                       │
│                                                              │
│  Propósito: Aislar el dominio de cambios en la API          │
└──────────────────────────────────────────────────────────────┘

INFRASTRUCTURE LAYER:
┌──────────────────────────────────────────────────────────────┐
│  StratusMapper (MapStruct)                                   │
│                                                              │
│  StratusEntity ◄──────────► StratusTransaction               │
│  (JPA/DB Layer)             (Domain Layer)                   │
│                                                              │
│  Propósito: Aislar el dominio de cambios en la BD           │
└──────────────────────────────────────────────────────────────┘


═══════════════════════════════════════════════════════════════════
                    COMMANDS vs DTOs vs EVENTS
═══════════════════════════════════════════════════════════════════

┌─────────────────────────────────────────────────────────────┐
│  INPUT (Cliente → Sistema)                                  │
│  ┌────────────────────────────────────────────────────┐     │
│  │  CreateStratusCommand                              │     │
│  │  - Intención de acción (imperativo)                │     │
│  │  - Puede fallar                                    │     │
│  │  - Tiempo futuro: "Crea una transacción"           │     │
│  └────────────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼ (SE PROCESA)
                            │
┌─────────────────────────────────────────────────────────────┐
│  OUTPUT (Sistema → Cliente)                                 │
│  ┌────────────────────────────────────────────────────┐     │
│  │  StratusDto                                        │     │
│  │  - Representación de datos                         │     │
│  │  - Para respuesta HTTP                             │     │
│  │  - Contiene toda la información visible al cliente │     │
│  └────────────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────┘
                            │
                            ▼ (SE PUBLICA)
                            │
┌─────────────────────────────────────────────────────────────┐
│  EVENT (Sistema → Kafka/Otros Sistemas)                     │
│  ┌────────────────────────────────────────────────────┐     │
│  │  StratusTransactionCreatedEvent                    │     │
│  │  - Hecho del pasado (inmutable)                    │     │
│  │  - Siempre ocurre (no puede fallar)                │     │
│  │  - Tiempo pasado: "Una transacción fue creada"     │     │
│  │  - Para integración asíncrona                      │     │
│  └────────────────────────────────────────────────────┘     │
└─────────────────────────────────────────────────────────────┘


═══════════════════════════════════════════════════════════════════
                     KAFKA ROUTING DINÁMICO
═══════════════════════════════════════════════════════════════════

                    StratusService.determineKafkaTopic()
                                  │
                                  │
                    ┌─────────────┴─────────────┐
                    │                           │
             status == "SUCCESS"         status == "FAILURE"
                    │                           │
                    ▼                           ▼
        ┌───────────────────────┐   ┌───────────────────────┐
        │  stratus-success-out  │   │  stratus-failed-out   │
        │                       │   │                       │
        │  Topic: stratus-success│   │  Topic: stratus-failed│
        └───────────────────────┘   └───────────────────────┘


═══════════════════════════════════════════════════════════════════
                    DEPENDENCIAS (DIRECCIÓN)
═══════════════════════════════════════════════════════════════════

Infrastructure ──────► Application ──────► Domain
(Adapters)            (Use Cases)        (Core Business)

✅ CORRECTO: Infrastructure depende de Domain (a través de ports)
✅ CORRECTO: Application depende de Domain
❌ NUNCA: Domain depende de Infrastructure o Application
```

## 🎯 Principios Clave

1. **Regla de Dependencia**: Solo hacia adentro (Domain no conoce Infrastructure)
2. **Ports & Adapters**: Interfaces en Domain, implementaciones en Infrastructure
3. **Inmutabilidad de Events**: Los eventos no se modifican una vez creados
4. **Separación de Concerns**: Cada capa tiene responsabilidad única
5. **Testabilidad**: Domain y Application son 100% testeables sin BD ni Kafka

## 🚀 Beneficios de esta Arquitectura

- ✅ **Mantenibilidad**: Fácil cambiar BD o Kafka sin tocar lógica
- ✅ **Testabilidad**: Domain sin dependencias externas
- ✅ **Escalabilidad**: Componentes desacoplados
- ✅ **Reusabilidad**: KafkaAdapter genérico para cualquier tópico
- ✅ **Flexibilidad**: Cambiar tecnologías sin afectar el core
