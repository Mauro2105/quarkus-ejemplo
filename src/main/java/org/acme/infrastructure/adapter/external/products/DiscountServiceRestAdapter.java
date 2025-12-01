package org.acme.infrastructure.adapter.external.products;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import org.acme.domain.port.products.DiscountServicePort;
import org.acme.infrastructure.config.AppConfig;
import org.eclipse.microprofile.rest.client.inject.RestClient;

/**
 * Implementación del puerto usando un cliente REST externo.
 * Esta clase está en infrastructure y puede usar CDI/Rest Client.
 */
@ApplicationScoped
public class DiscountServiceRestAdapter implements DiscountServicePort {

    @Inject
    @RestClient
    ExternalProductClient client;

    @Inject
    AppConfig appConfig; // <- inyectado

    @Override
    public Double getDiscountPercentage(Long productId) {
        // ejemplo de uso: logging / fallback / timeouts dinámicos
        String base = appConfig.getExternalBaseUrl();
        // puede usarse para decidir comportamiento si base está vacía
        try {
            DiscountDto dto = client.getDiscount(productId);
            return dto == null ? 0.0 : dto.getPercentage();
        } catch (Exception e) {
            return 0.0;
        }
    }
}