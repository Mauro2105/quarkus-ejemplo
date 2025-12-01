package org.acme.domain.port.products;

import io.smallrye.mutiny.Uni;
import java.util.List;
import java.util.Optional;

import org.acme.domain.model.products.Product;

public interface ProductRepositoryPort {
    Uni<Product> save(Product product);
    Optional<Product> findById(Long id);
    List<Product> findAll();
}
