package org.acme.application.usecase.banking;

import org.acme.application.commands.banking.CreateBankingCommand;
import org.acme.domain.model.banking.BankingTransaction;
import org.acme.domain.service.banking.BankingService;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;

/**
 * 🎯 USE CASE - Versión REACTIVA
 * 
 * Demuestra el modelo reactivo con Uni<>
 */
@ApplicationScoped
public class CreateBankingReactiveUseCase {

    private static final Logger LOG = Logger.getLogger(CreateBankingReactiveUseCase.class);

    private final BankingService bankingService;

    public CreateBankingReactiveUseCase(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    public Uni<BankingTransaction> execute(CreateBankingCommand command) {
        String threadName = Thread.currentThread().getName();
        long threadId = Thread.currentThread().getId();
        
        LOG.infof("⚡ [REACTIVE-UC] START - Thread[%d-%s] - TX: %s", 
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

        // Flujo reactivo: process → save
        return bankingService.processTransactionReactive(transaction)
                .onItem().transformToUni(processed -> {
                    String threadNameProcess = Thread.currentThread().getName();
                    long threadIdProcess = Thread.currentThread().getId();
                    
                    LOG.infof("⚡ [REACTIVE-UC] After processing - Thread[%d-%s]", 
                             threadIdProcess, threadNameProcess);
                    
                    return bankingService.save(processed);
                })
                .onItem().transform(saved -> {
                    String threadNameSave = Thread.currentThread().getName();
                    long threadIdSave = Thread.currentThread().getId();
                    
                    LOG.infof("⚡ [REACTIVE-UC] END - Thread[%d-%s] - Saved ID: %d", 
                             threadIdSave, threadNameSave, saved.getId());
                    
                    return saved;
                });
    }
}
