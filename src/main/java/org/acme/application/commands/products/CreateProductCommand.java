// ...existing code...
package org.acme.application.commands.products;

public class CreateProductCommand {
    // ...existing fields...
    private Long id;
    private String name;
    private Double price;

    // getters añadidos
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Double getPrice() {
        return price;
    }

    // opcional: setters si usas deserialización que las necesita
    public void setId(Long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
// ...existing code...