package org.acme.infrastructure.adapter.external.products;

import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

/**
 * Cliente REST externo (MicroProfile Rest Client). La URL se configura en application.properties:
 * quarkus.rest-client."org.acme.infrastructure.adapter.external.ExternalProductClient".url=...
 */
@Path("/external-products")
@RegisterRestClient(configKey = "external.product")
public interface ExternalProductClient {
    @GET
    @Path("/discount/{id}")
    DiscountDto getDiscount(@PathParam("id") Long id);
}