package org.acme.infrastructure.adapter.persistence.products;


import org.acme.domain.model.products.Product;
import org.acme.domain.port.products.ProductRepositoryPort;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ProductRepositoryJpa implements ProductRepositoryPort {

    private final EntityManager em;

    public ProductRepositoryJpa(EntityManager em) {
        this.em = em;
    }

    @Override
    @Transactional
    public Uni<Product> save(Product product) {
        return Uni.createFrom().item(() -> {
            ProductEntity entity = ProductMapper.toEntity(product);
            if (entity.id == null) {
                em.persist(entity);
                return ProductMapper.toDomain(entity);
            } else {
                ProductEntity merged = em.merge(entity);
                return ProductMapper.toDomain(merged);
            }
        });
    }

    @Override
    public Optional<Product> findById(Long id) {
        ProductEntity e = em.find(ProductEntity.class, id);
        return Optional.ofNullable(ProductMapper.toDomain(e));
    }

    @Override
    public List<Product> findAll() {
        return em.createQuery("select p from ProductEntity p", ProductEntity.class)
                 .getResultList().stream().map(ProductMapper::toDomain).toList();
    }
}