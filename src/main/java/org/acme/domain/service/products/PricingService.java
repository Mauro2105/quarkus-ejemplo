package org.acme.domain.service.products;

import org.acme.domain.model.products.Product;
import org.acme.domain.port.products.DiscountServicePort;

import java.util.Objects;

/**
 * Servicio de dominio puro: reglas de cálculo de precio.
 * No depende de frameworks; recibe un puerto para obtener datos externos.
 */
public class PricingService {

    /**
     * Calcula precio final aplicando descuento obtenido via puerto.
     * Si discountPercentage es null o <= 0 -> devuelve precio original.
     */
    public Double calculateFinalPrice(Product product, DiscountServicePort discountPort) {
        Objects.requireNonNull(product, "product required");
        Double discount = 0.0;
        if (discountPort != null) {
            Double d = discountPort.getDiscountPercentage(product.getId());
            if (d != null && d > 0) discount = d;
        }
        return product.getPrice() * (1.0 - discount);
    }
}