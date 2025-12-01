package org.acme.domain.port.stratus;

import org.acme.domain.model.stratus.StratusTransaction;
import io.smallrye.mutiny.Uni;
import java.util.List;

public interface StratusRepositoryPort {
    Uni<StratusTransaction> save(StratusTransaction transaction);
    Uni<StratusTransaction> findById(Long id);
    Uni<List<StratusTransaction>> findAll();
    Uni<List<StratusTransaction>> findByStatus(String status);
}
