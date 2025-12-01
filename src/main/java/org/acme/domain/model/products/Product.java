package org.acme.domain.model.products;

import java.util.Objects;

public class Product {
    private final Long id;
    private final String name;
    private final Double price;

    public Product(Long id, String name, Double price) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name required");
        if (price == null || price <= 0) throw new IllegalArgumentException("price must be > 0");
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public Double getPrice() { return price; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product p = (Product) o;
        return Objects.equals(id, p.id) && name.equals(p.name) && price.equals(p.price);
    }

    @Override
    public int hashCode() { return Objects.hash(id, name, price); }
    @Override
    public String toString() { return "Product{" + "id=" + id + ", name='" + name + '\'' + ", price=" + price + '}'; }
}