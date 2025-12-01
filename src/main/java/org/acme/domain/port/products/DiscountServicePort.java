package org.acme.domain.port.products;

/**
 * Puerto del dominio para obtener descuentos aplicables a un producto.
 */
public interface DiscountServicePort {
    /**
     * Devuelve el porcentaje de descuento (ej. 0.10 = 10%) para el producto.
     * Retornar 0.0 o null si no hay descuento.
     */
    Double getDiscountPercentage(Long productId);
}