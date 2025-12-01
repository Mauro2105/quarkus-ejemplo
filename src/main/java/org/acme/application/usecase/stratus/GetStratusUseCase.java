package org.acme.application.usecase.stratus;

import org.acme.domain.model.stratus.StratusTransaction;
import org.acme.domain.service.stratus.StratusService;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class GetStratusUseCase {

    private final StratusService stratusService;

    public GetStratusUseCase(StratusService stratusService) {
        this.stratusService = stratusService;
    }

    public Uni<List<StratusTransaction>> findAll() {
        return stratusService.findAll();
    }

    public Uni<StratusTransaction> findById(Long id) {
        return stratusService.findById(id);
    }

    public Uni<List<StratusTransaction>> findByStatus(String status) {
        return stratusService.findByStatus(status);
    }
}
