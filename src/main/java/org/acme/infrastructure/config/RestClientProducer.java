package org.acme.infrastructure.config;

import org.acme.infrastructure.adapter.external.products.ExternalProductClient;
import org.eclipse.microprofile.rest.client.RestClientBuilder;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import java.net.URI;

@ApplicationScoped
public class RestClientProducer {

    @Inject
    AppConfig appConfig;

    @Produces
    public ExternalProductClient externalProductClient() {
        URI base = URI.create(appConfig.getExternalBaseUrl());
        return RestClientBuilder.newBuilder()
                .baseUri(base)
                .build(ExternalProductClient.class);
    }
}