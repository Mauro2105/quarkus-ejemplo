package org.acme.application.usecase.banking;

import org.acme.application.commands.banking.CreateBankingCommand;
import org.acme.domain.model.banking.BankingTransaction;
import org.acme.domain.service.banking.BankingService;

import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;

/**
 * 🐌 USE CASE - Versión BLOQUEANTE
 * 
 * Demuestra el modelo tradicional bloqueante
 */
@ApplicationScoped
public class CreateBankingBlockingUseCase {

    private static final Logger LOG = Logger.getLogger(CreateBankingBlockingUseCase.class);

    private final BankingService bankingService;

    public CreateBankingBlockingUseCase(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    public BankingTransaction execute(CreateBankingCommand command) {
        String threadName = Thread.currentThread().getName();
        long threadId = Thread.currentThread().getId();
        
        LOG.infof("🐌 [BLOCKING-UC] START - Thread[%d-%s] - TX: %s", 
                 threadId, threadName, command.getTransactionId());

        BankingTransaction transaction = new BankingTransaction(
            null,
            command.getTransactionId(),
            command.getAccountFrom(),
            command.getAccountTo(),
            command.getAmount(),
            command.getTransactionType(),
            "PENDING",
            command.getDescription(),
            LocalDateTime.now(),
            null
        );

        // Flujo bloqueante: process (bloquea) → save
        BankingTransaction processed = bankingService.processTransactionBlocking(transaction);
        
        LOG.infof("🐌 [BLOCKING-UC] After processing - Thread[%d-%s]", 
                 threadId, threadName);
        
        BankingTransaction saved = bankingService.save(processed).await().indefinitely();
        
        LOG.infof("🐌 [BLOCKING-UC] END - Thread[%d-%s] - Saved ID: %d", 
                 threadId, threadName, saved.getId());
        
        return saved;
    }
}
