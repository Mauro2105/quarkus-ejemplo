package org.acme.infrastructure.adapter.rest.products;

import org.acme.application.commands.products.CreateProductCommand;
import org.acme.application.usecase.products.CreateProductUseCase;
import org.acme.application.usecase.products.GetProductsUseCase;
import org.acme.domain.model.products.Product;

import io.smallrye.mutiny.Uni;
import io.smallrye.common.annotation.Blocking;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.util.List;

@Path("/products")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class ProductResource {

    private final CreateProductUseCase createProductUseCase;
    private final GetProductsUseCase getProductsUseCase;

    public ProductResource(CreateProductUseCase createProductUseCase, GetProductsUseCase getProductsUseCase) {
        this.createProductUseCase = createProductUseCase;
        this.getProductsUseCase = getProductsUseCase;
    }

    @POST
    public Uni<Product> create(CreateProductCommand request) {
        return createProductUseCase.execute(request);
    }

    @GET
    public List<Product> list() {
        return getProductsUseCase.execute();
    }
}
