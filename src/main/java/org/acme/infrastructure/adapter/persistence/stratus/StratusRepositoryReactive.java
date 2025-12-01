package org.acme.infrastructure.adapter.persistence.stratus;

import org.acme.domain.model.stratus.StratusTransaction;
import org.acme.domain.port.stratus.StratusRepositoryPort;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import java.util.List;

@ApplicationScoped
@Transactional
public class StratusRepositoryReactive implements StratusRepositoryPort {

    private final EntityManager em;
    private final StratusMapper stratusMapper;

    public StratusRepositoryReactive(EntityManager em, StratusMapper stratusMapper) {
        this.em = em;
        this.stratusMapper = stratusMapper;
    }

    @Override
    public Uni<StratusTransaction> save(StratusTransaction transaction) {
        return Uni.createFrom().item(() -> {
            StratusEntity entity = stratusMapper.toEntity(transaction);
            em.persist(entity);
            em.flush();
            return stratusMapper.toDomain(entity);
        });
    }

    @Override
    public Uni<StratusTransaction> findById(Long id) {
        return Uni.createFrom().item(() -> {
            StratusEntity entity = em.find(StratusEntity.class, id);
            return entity != null ? stratusMapper.toDomain(entity) : null;
        });
    }

    @Override
    public Uni<List<StratusTransaction>> findAll() {
        return Uni.createFrom().item(() -> {
            return em.createQuery("SELECT s FROM StratusEntity s ORDER BY s.createdAt DESC", StratusEntity.class)
                    .getResultList()
                    .stream()
                    .map(stratusMapper::toDomain)
                    .toList();
        });
    }

    @Override
    public Uni<List<StratusTransaction>> findByStatus(String estado) {
        return Uni.createFrom().item(() -> {
            return em.createQuery("SELECT s FROM StratusEntity s WHERE s.estado = :estado ORDER BY s.createdAt DESC", StratusEntity.class)
                    .setParameter("estado", estado)
                    .getResultList()
                    .stream()
                    .map(stratusMapper::toDomain)
                    .toList();
        });
    }
}
