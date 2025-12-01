package org.acme.infrastructure.adapter.persistence.banking;

import org.acme.domain.model.banking.BankingTransaction;
import org.acme.domain.port.banking.BankingRepositoryPort;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.jboss.logging.Logger;

import java.util.List;

@ApplicationScoped
@Transactional
public class BankingRepositoryReactive implements BankingRepositoryPort {

    private static final Logger LOG = Logger.getLogger(BankingRepositoryReactive.class);

    private final EntityManager em;
    private final BankingMapper mapper;

    public BankingRepositoryReactive(EntityManager em, BankingMapper mapper) {
        this.em = em;
        this.mapper = mapper;
    }

    @Override
    public Uni<BankingTransaction> save(BankingTransaction transaction) {
        return Uni.createFrom().item(() -> {
            String threadName = Thread.currentThread().getName();
            long threadId = Thread.currentThread().getId();
            
            LOG.infof("💾 [REPO] Saving - Thread[%d-%s] - TX: %s", 
                     threadId, threadName, transaction.getTransactionId());
            
            BankingEntity entity = mapper.toEntity(transaction);
            em.persist(entity);
            em.flush();
            
            LOG.infof("💾 [REPO] Saved - Thread[%d-%s] - ID: %d", 
                     threadId, threadName, entity.id);
            
            return mapper.toDomain(entity);
        });
    }

    @Override
    public Uni<BankingTransaction> findById(Long id) {
        return Uni.createFrom().item(() -> {
            BankingEntity entity = em.find(BankingEntity.class, id);
            return entity != null ? mapper.toDomain(entity) : null;
        });
    }

    @Override
    public Uni<List<BankingTransaction>> findAll() {
        return Uni.createFrom().item(() -> {
            return em.createQuery("SELECT b FROM BankingEntity b ORDER BY b.createdAt DESC", BankingEntity.class)
                    .getResultList()
                    .stream()
                    .map(mapper::toDomain)
                    .toList();
        });
    }

    @Override
    public Uni<List<BankingTransaction>> findByStatus(String status) {
        return Uni.createFrom().item(() -> {
            return em.createQuery("SELECT b FROM BankingEntity b WHERE b.status = :status ORDER BY b.createdAt DESC", BankingEntity.class)
                    .setParameter("status", status)
                    .getResultList()
                    .stream()
                    .map(mapper::toDomain)
                    .toList();
        });
    }
}
