package org.acme.domain.port.banking;

import org.acme.domain.model.banking.BankingTransaction;
import io.smallrye.mutiny.Uni;
import java.util.List;

public interface BankingRepositoryPort {
    Uni<BankingTransaction> save(BankingTransaction transaction);
    Uni<BankingTransaction> findById(Long id);
    Uni<List<BankingTransaction>> findAll();
    Uni<List<BankingTransaction>> findByStatus(String status);
}
