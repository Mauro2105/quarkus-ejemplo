package org.acme.domain.service.banking;

import org.acme.domain.model.banking.BankingTransaction;
import org.acme.domain.port.banking.BankingRepositoryPort;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 🏦 DOMAIN SERVICE - BankingService
 * 
 * Este servicio incluye simulación de procesamiento para demostrar:
 * - Cómo los threads manejan operaciones asíncronas
 * - Diferencia entre reactive y blocking
 */
@ApplicationScoped
public class BankingService {

    private static final Logger LOG = Logger.getLogger(BankingService.class);

    private final BankingRepositoryPort repository;

    public BankingService(BankingRepositoryPort repository) {
        this.repository = repository;
    }

    public Uni<BankingTransaction> save(BankingTransaction transaction) {
        return repository.save(transaction);
    }

    public Uni<BankingTransaction> findById(Long id) {
        return repository.findById(id);
    }

    public Uni<List<BankingTransaction>> findAll() {
        return repository.findAll();
    }

    public Uni<List<BankingTransaction>> findByStatus(String status) {
        return repository.findByStatus(status);
    }

    /**
     * Simula procesamiento bancario externo (API, validaciones, etc.)
     * 
     * REACTIVO: Este delay NO bloquea el thread
     * - El thread queda liberado durante el delay
     * - Puede procesar otras requests
     * - Escalabilidad alta
     */
    public Uni<BankingTransaction> processTransactionReactive(BankingTransaction transaction) {
        String threadName = Thread.currentThread().getName();
        long threadId = Thread.currentThread().getId();
        
        LOG.infof("⚡ [REACTIVE] Processing START - Thread[%d-%s] - TX: %s", 
                 threadId, threadName, transaction.getTransactionId());
        
        // Simula llamada a servicio externo (500ms)
        return Uni.createFrom().item(transaction)
                .onItem().delayIt().by(Duration.ofMillis(500))
                .onItem().transform(tx -> {
                    String threadNameAfter = Thread.currentThread().getName();
                    long threadIdAfter = Thread.currentThread().getId();
                    
                    tx.setStatus("SUCCESS");
                    tx.setProcessedAt(LocalDateTime.now());
                    
                    LOG.infof("⚡ [REACTIVE] Processing END - Thread[%d-%s] - TX: %s", 
                             threadIdAfter, threadNameAfter, tx.getTransactionId());
                    
                    if (!threadName.equals(threadNameAfter)) {
                        LOG.infof("🔄 [REACTIVE] Thread SWITCH detected! Before: %s → After: %s", 
                                 threadName, threadNameAfter);
                    }
                    
                    return tx;
                });
    }

    /**
     * Versión BLOQUEANTE del procesamiento
     * 
     * BLOQUEANTE: Este sleep BLOQUEA el thread
     * - El thread queda ocupado durante todo el sleep
     * - NO puede procesar otras requests
     * - Escalabilidad limitada
     */
    public BankingTransaction processTransactionBlocking(BankingTransaction transaction) {
        String threadName = Thread.currentThread().getName();
        long threadId = Thread.currentThread().getId();
        
        LOG.infof("🐌 [BLOCKING] Processing START - Thread[%d-%s] - TX: %s", 
                 threadId, threadName, transaction.getTransactionId());
        
        try {
            // BLOQUEA el thread por 500ms
            Thread.sleep(500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        transaction.setStatus("SUCCESS");
        transaction.setProcessedAt(LocalDateTime.now());
        
        LOG.infof("🐌 [BLOCKING] Processing END - Thread[%d-%s] - TX: %s", 
                 threadId, threadName, transaction.getTransactionId());
        
        return transaction;
    }
}
