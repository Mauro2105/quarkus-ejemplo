package org.acme.infrastructure.adapter.persistence.products;

import jakarta.persistence.*;

@Entity
@Table(name = "product")
public class ProductEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    
    public String name;
    public Double price;
}