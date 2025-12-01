package org.acme.application.usecase.stratus;

import org.acme.application.commands.stratus.CreateStratusCommand;
import org.acme.domain.model.stratus.StratusTransaction;
import org.acme.domain.service.stratus.StratusService;
import org.acme.domain.port.message.MessageBrokerPort;
import org.acme.domain.event.StratusTransactionCreatedEvent;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;
import java.time.LocalDateTime;

@ApplicationScoped
public class CreateStratusUseCase {

    private static final Logger LOG = Logger.getLogger(CreateStratusUseCase.class);

    private final StratusService stratusService;
    private final MessageBrokerPort messageBrokerPort;

    public CreateStratusUseCase(StratusService stratusService, MessageBrokerPort messageBrokerPort) {
        this.stratusService = stratusService;
        this.messageBrokerPort = messageBrokerPort;
    }

    public Uni<StratusTransaction> execute(CreateStratusCommand command) {
        LOG.infof("🔍 UseCase - Creating transaction with estado: %s", command.getEstado());
        
        // Crear el modelo de dominio desde el command
        StratusTransaction transaction = new StratusTransaction(
            null,
            command.getTransactionId(),
            command.getAccountNumber(),
            command.getAmount(),
            command.getMerchantName(),
            command.getSource(),
            command.getEstado(),
            command.getRawDataAsJson(),
            LocalDateTime.now()
        );

        LOG.infof("🔍 Transaction created - estado: %s, isSuccess: %s, isFailure: %s", 
                  transaction.getEstado(), transaction.isSuccess(), transaction.isFailure());

        // Guardar en BD y luego enviar a Kafka según el status
        return stratusService.save(transaction)
            .onItem().call(savedTransaction -> {
                LOG.infof("💾 Transaction saved - ID: %s, estado: %s", savedTransaction.getId(), savedTransaction.getEstado());
                
                // Determinar el tópico según el status
                String topic = stratusService.determineKafkaTopic(savedTransaction);
                
                LOG.infof("📤 Sending to Kafka topic: %s", topic);
                
                // Crear el evento de dominio
                StratusTransactionCreatedEvent event = new StratusTransactionCreatedEvent(
                    savedTransaction.getId(),
                    savedTransaction.getTransactionId(),
                    savedTransaction.getAccountNumber(),
                    savedTransaction.getAmount(),
                    savedTransaction.getMerchantName(),
                    savedTransaction.getSource(),
                    savedTransaction.getEstado(),
                    savedTransaction.getRawData(),
                    savedTransaction.getCreatedAt()
                );
                
                // Enviar a Kafka de manera reactiva
                return messageBrokerPort.sendMessage(topic, event);
            });
    }
}
