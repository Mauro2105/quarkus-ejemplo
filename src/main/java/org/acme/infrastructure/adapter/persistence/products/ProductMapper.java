package org.acme.infrastructure.adapter.persistence.products;

import org.acme.domain.model.products.Product;

public class ProductMapper {
    public static Product toDomain(ProductEntity e) {
        if (e == null) return null;
        return new Product(e.id, e.name, e.price);
    }

    public static ProductEntity toEntity(Product p) {
        if (p == null) return null;
        ProductEntity e = new ProductEntity();
        e.id = p.getId();
        e.name = p.getName();
        e.price = p.getPrice();
        return e;
    }
}

