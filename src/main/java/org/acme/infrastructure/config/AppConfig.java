package org.acme.infrastructure.config;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class AppConfig {
    @ConfigProperty(name = "app.external.api.base-url", defaultValue = "")
    String externalBaseUrl;

    public String getExternalBaseUrl() { return externalBaseUrl; }
}