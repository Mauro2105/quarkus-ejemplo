package org.acme.domain.event;

public class ProductCreatedEvent {
    private Long id;
    private String name;
    private Double price;

    public ProductCreatedEvent() {
    }

    public ProductCreatedEvent(Long id, String name, Double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Double getPrice() {
        return price;
    }
}
