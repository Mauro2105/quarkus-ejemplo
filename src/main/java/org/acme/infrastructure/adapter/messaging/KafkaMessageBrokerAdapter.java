package org.acme.infrastructure.adapter.messaging;

import org.acme.domain.port.message.MessageBrokerPort;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import java.util.HashMap;
import java.util.Map;

/**
 * 📨 INFRASTRUCTURE ADAPTER - KafkaMessageBrokerAdapter
 * 
 * ¿QUÉ ES ESTE ADAPTER?
 * - IMPLEMENTA el MessageBrokerPort (Outbound Port)
 * - Conecta el dominio con Kafka (tecnología externa)
 * - Envía eventos de dominio a tópicos de Kafka
 * 
 * ARQUITECTURA HEXAGONAL:
 * 
 *   Domain Layer              Infrastructure Layer
 *   ┌──────────────────┐     ┌────────────────────────┐
 *   │ UseCase          │────▶│ MessageBrokerPort      │ (Interface)
 *   │ (publica evento) │     │ (define QUÉ hacer)     │
 *   └──────────────────┘     └────────────────────────┘
 *                                      △
 *                                      │ implementa
 *                                      │
 *                      ┌───────────────────────────────────┐
 *                      │ KafkaMessageBrokerAdapter         │ (ESTE ARCHIVO)
 *                      │ (implementa CÓMO hacerlo)         │
 *                      └───────────────────────────────────┘
 *                                      │
 *                                      ▼
 *                              Kafka Confluent Cloud
 *                              ├─ users-out
 *                              ├─ stratus-success-out
 *                              ├─ stratus-failed-out
 *                              ├─ fiduciaria-success-out
 *                              └─ fiduciaria-failed-out
 * 
 * RESPONSABILIDADES:
 * 1. ✅ Implementar envío de mensajes a Kafka
 * 2. ✅ Gestionar múltiples emitters (channels)
 * 3. ✅ Routing dinámico (decidir a qué tópico enviar)
 * 4. ✅ Manejar errores de envío
 * 
 * ¿POR QUÉ ESTE DISEÑO?
 * - El dominio NO sabe que usa Kafka
 * - Podrías cambiar a RabbitMQ, SQS, etc. sin tocar el dominio
 * - Testeable (puedes mockear el port)
 * - Inversión de dependencias (SOLID)
 * 
 * EMITTERS:
 * - @Channel: Inyecta un emisor de Kafka
 * - Cada channel corresponde a un tópico configurado
 * - Se guardan en un Map para acceso dinámico
 * 
 * FLUJO:
 * 1. UseCase crea evento: FiduciaryTransactionCreatedEvent
 * 2. UseCase determina tópico: "fiduciaria-success-out"
 * 3. UseCase llama: messageBrokerPort.sendMessage(topic, event)
 * 4. Este adapter busca el emitter en el Map
 * 5. Emitter serializa a JSON y envía a Kafka
 * 6. Kafka distribuye a consumidores
 */
@ApplicationScoped
public class KafkaMessageBrokerAdapter implements MessageBrokerPort {

    private final Map<String, Emitter<?>> emitters = new HashMap<>();

    /**
     * Constructor con inyección de todos los emitters
     * 
     * Quarkus inyecta automáticamente cada @Channel configurado en application.properties
     * 
     * CHANNELS CONFIGURADOS:
     * - users-out → tópico "STRATUS"
     * - stratus-success-out → tópico "stratus-success"
     * - stratus-failed-out → tópico "stratus-failed"
     * - fiduciaria-success-out → tópico "fiduciaria-success" ⭐ NUEVO
     * - fiduciaria-failed-out → tópico "fiduciaria-failed" ⭐ NUEVO
     */
    @Inject
    public KafkaMessageBrokerAdapter(
            @Channel("users-out") Emitter<Object> userEmitter,
            @Channel("stratus-success-out") Emitter<Object> stratusSuccessEmitter,
            @Channel("stratus-failed-out") Emitter<Object> stratusFailedEmitter,
            @Channel("fiduciaria-success-out") Emitter<Object> fiduciariaSuccessEmitter,
            @Channel("fiduciaria-failed-out") Emitter<Object> fiduciariaFailedEmitter) {
        emitters.put("users-out", userEmitter);
        emitters.put("stratus-success-out", stratusSuccessEmitter);
        emitters.put("stratus-failed-out", stratusFailedEmitter);
        emitters.put("fiduciaria-success-out", fiduciariaSuccessEmitter);
        emitters.put("fiduciaria-failed-out", fiduciariaFailedEmitter);
    }

    /**
     * Envía un mensaje a Kafka de manera reactiva
     * 
     * @param topic El nombre del channel (no el tópico de Kafka)
     * @param payload El evento/objeto a enviar (será serializado a JSON)
     * @return Uni<Void> que completa cuando se envía el mensaje
     * 
     * EJEMPLO:
     * topic = "fiduciaria-success-out"
     * payload = FiduciaryTransactionCreatedEvent con:
     *   - id: 1
     *   - fullCustomerName: "María González" ← CAMPO TRANSFORMADO
     *   - estado: "SUCCESS"
     * 
     * RESULTADO:
     * Kafka recibe en tópico "fiduciaria-success":
     * {
     *   "id": 1,
     *   "fullCustomerName": "María González",
     *   "estado": "SUCCESS",
     *   ...
     * }
     */
    @Override
    public Uni<Void> sendMessage(String topic, Object payload) {
        Emitter<Object> emitter = (Emitter<Object>) emitters.get(topic);
        if (emitter != null) {
            return Uni.createFrom().completionStage(() -> emitter.send(payload));
        }
        return Uni.createFrom().failure(new IllegalArgumentException("No emitter for topic: " + topic));
    }
}
