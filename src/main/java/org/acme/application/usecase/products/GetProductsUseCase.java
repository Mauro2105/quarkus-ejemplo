package org.acme.application.usecase.products;

import org.acme.domain.model.products.Product;
import org.acme.domain.port.products.ProductRepositoryPort;

import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class GetProductsUseCase {

    private final ProductRepositoryPort repository;

    public GetProductsUseCase(ProductRepositoryPort repository) {
        this.repository = repository;
    }

    public List<Product> execute() {
        return repository.findAll();
    }
}