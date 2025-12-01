package org.acme.application.usecase.fiduciary;

import org.acme.application.commands.fiduciary.CreateFiduciaryCommand;
import org.acme.domain.model.fiduciary.FiduciaryTransaction;
import org.acme.domain.service.fiduciary.FiduciaryService;
import org.acme.domain.port.message.MessageBrokerPort;
import org.acme.domain.event.FiduciaryTransactionCreatedEvent;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;
import java.time.LocalDateTime;

/**
 * 🎯 APPLICATION USE CASE - CreateFiduciaryUseCase
 * 
 * ¿QUÉ ES UN USE CASE?
 * - Representa un CASO DE USO del negocio
 * - Orquesta el flujo completo de una operación
 * - NO contiene lógica de negocio (eso está en Domain)
 * - SÍ coordina Domain Services, Repositories, Message Brokers
 * 
 * RESPONSABILIDADES:
 * 1. ✅ Recibir el Command (entrada)
 * 2. ✅ Crear el Domain Model
 * 3. ✅ Delegar lógica de negocio al Domain Service
 * 4. ✅ Guardar en BD (a través del port)
 * 5. ✅ Publicar eventos (Kafka)
 * 6. ✅ Manejar transacciones y errores
 * 
 * USE CASE vs DOMAIN SERVICE:
 * ┌──────────────────────────────────────────────────────┐
 * │ USE CASE                │ DOMAIN SERVICE             │
 * ├──────────────────────────────────────────────────────┤
 * │ ORQUESTACIÓN            │ LÓGICA DE NEGOCIO          │
 * │ "Cómo hacer las cosas"  │ "Qué reglas aplicar"       │
 * │ Coordina servicios      │ Implementa reglas          │
 * │ Application Layer       │ Domain Layer               │
 * └──────────────────────────────────────────────────────┘
 * 
 * FLUJO COMPLETO:
 * 
 * 1. HTTP Request → FiduciaryResource (Infrastructure)
 * 2. Resource crea CreateFiduciaryCommand
 * 3. Resource llama a CreateFiduciaryUseCase (Application)
 * 4. UseCase crea FiduciaryTransaction (Domain)
 * 5. UseCase guarda via FiduciaryService → Repository (Infrastructure)
 * 6. UseCase determina topic via FiduciaryService (Domain)
 * 7. UseCase publica evento via MessageBrokerPort (Infrastructure)
 * 8. Response vuelve al cliente
 * 
 * EJEMPLO DE TRANSFORMACIÓN ETL:
 * 
 * INPUT (Command):
 *   firstName: "Juan"
 *   lastName: "Pérez"
 * 
 * TRANSFORM (Domain Model):
 *   transaction.getFullCustomerName() → "Juan Pérez"
 * 
 * OUTPUT (Event a Kafka):
 *   fullCustomerName: "Juan Pérez"
 */
@ApplicationScoped
public class CreateFiduciaryUseCase {

    private static final Logger LOG = Logger.getLogger(CreateFiduciaryUseCase.class);

    private final FiduciaryService fiduciaryService;
    private final MessageBrokerPort messageBrokerPort;

    public CreateFiduciaryUseCase(FiduciaryService fiduciaryService, MessageBrokerPort messageBrokerPort) {
        this.fiduciaryService = fiduciaryService;
        this.messageBrokerPort = messageBrokerPort;
    }

    /**
     * Ejecuta el caso de uso de crear una transacción fiduciaria
     * 
     * PASOS:
     * 1. Crear Domain Model desde Command
     * 2. Guardar en BD
     * 3. Aplicar TRANSFORMACIÓN (firstName + lastName → fullCustomerName)
     * 4. Determinar tópico Kafka según estado
     * 5. Publicar evento con campo transformado
     * 
     * @param command El command con los datos de entrada
     * @return La transacción guardada (reactivamente)
     */
    public Uni<FiduciaryTransaction> execute(CreateFiduciaryCommand command) {
        LOG.infof("🔍 UseCase - Creating fiduciary transaction with estado: %s", command.getEstado());
        LOG.infof("📊 Input data - firstName: %s, lastName: %s", command.getFirstName(), command.getLastName());
        
        // PASO 1: Crear el Domain Model desde el Command
        FiduciaryTransaction transaction = new FiduciaryTransaction(
            null,
            command.getTransactionId(),
            command.getAccountNumber(),
            command.getAmount(),
            command.getFirstName(),
            command.getLastName(),
            command.getBankName(),
            command.getSource(),
            command.getEstado(),
            command.getRawDataAsJson(),
            LocalDateTime.now()
        );

        LOG.infof("🔍 Transaction created - estado: %s, isSuccess: %s, isFailure: %s", 
                  transaction.getEstado(), transaction.isSuccess(), transaction.isFailure());
        
        // ⭐ TRANSFORMACIÓN ETL aplicada en el Domain Model
        String fullName = transaction.getFullCustomerName();
        LOG.infof("🔄 ETL Transformation applied - fullCustomerName: %s", fullName);

        // PASO 2 y 3: Guardar en BD y luego publicar a Kafka
        return fiduciaryService.save(transaction)
            .onItem().call(savedTransaction -> {
                LOG.infof("💾 Transaction saved - ID: %s, estado: %s", 
                         savedTransaction.getId(), savedTransaction.getEstado());
                
                // PASO 4: Determinar el tópico Kafka según el estado (lógica de negocio)
                String topic = fiduciaryService.determineKafkaTopic(savedTransaction);
                
                LOG.infof("📤 Sending to Kafka topic: %s", topic);
                
                // PASO 5: Crear el evento de dominio con el campo TRANSFORMADO
                FiduciaryTransactionCreatedEvent event = new FiduciaryTransactionCreatedEvent(
                    savedTransaction.getId(),
                    savedTransaction.getTransactionId(),
                    savedTransaction.getAccountNumber(),
                    savedTransaction.getAmount(),
                    savedTransaction.getFirstName(),
                    savedTransaction.getLastName(),
                    savedTransaction.getFullCustomerName(),  // ⭐ CAMPO TRANSFORMADO
                    savedTransaction.getBankName(),
                    savedTransaction.getSource(),
                    savedTransaction.getEstado(),
                    savedTransaction.getRawData(),
                    savedTransaction.getCreatedAt()
                );
                
                LOG.infof("📨 Event created with fullCustomerName: %s", event.getFullCustomerName());
                
                // Publicar a Kafka de manera reactiva
                return messageBrokerPort.sendMessage(topic, event);
            });
    }
}
