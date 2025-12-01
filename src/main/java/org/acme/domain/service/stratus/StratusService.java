package org.acme.domain.service.stratus;

import org.acme.domain.model.stratus.StratusTransaction;
import org.acme.domain.port.stratus.StratusRepositoryPort;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class StratusService {

    private final StratusRepositoryPort stratusRepositoryPort;

    public StratusService(StratusRepositoryPort stratusRepositoryPort) {
        this.stratusRepositoryPort = stratusRepositoryPort;
    }

    public Uni<StratusTransaction> save(StratusTransaction transaction) {
        return stratusRepositoryPort.save(transaction);
    }

    public Uni<StratusTransaction> findById(Long id) {
        return stratusRepositoryPort.findById(id);
    }

    public Uni<List<StratusTransaction>> findAll() {
        return stratusRepositoryPort.findAll();
    }

    public Uni<List<StratusTransaction>> findByStatus(String status) {
        return stratusRepositoryPort.findByStatus(status);
    }

    public String determineKafkaTopic(StratusTransaction transaction) {
        if (transaction.isSuccess()) {
            return "stratus-success-out";
        } else if (transaction.isFailure()) {
            return "stratus-failed-out";
        }
        throw new IllegalArgumentException("Invalid estado: " + transaction.getEstado());
    }
}
