package org.acme.application.usecase.products;

import org.acme.application.commands.products.CreateProductCommand;
import org.acme.domain.model.products.Product;
import org.acme.domain.port.products.DiscountServicePort;
import org.acme.domain.port.products.ProductRepositoryPort;
import org.acme.domain.service.products.PricingService;

import org.acme.domain.port.message.MessageBrokerPort;
import org.acme.domain.event.ProductCreatedEvent;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class CreateProductUseCase {

    private final ProductRepositoryPort repository;
    private final MessageBrokerPort messageBrokerPort;
    private final DiscountServicePort discountService;

    public CreateProductUseCase(ProductRepositoryPort repository, MessageBrokerPort messageBrokerPort, DiscountServicePort discountService) {
        this.repository = repository;
        this.messageBrokerPort = messageBrokerPort;
        this.discountService = discountService;
    }

    public Uni<Product> execute(CreateProductCommand cmd) {
        Product product = new Product(cmd.getId(), cmd.getName(), cmd.getPrice());

        // usar el servicio de dominio (puro) para calcular precio final
        PricingService pricing = new PricingService();
        Double finalPrice = pricing.calculateFinalPrice(product, discountService);

        // crear nuevo dominio con precio final (Product es inmutable en nuestro diseño)
        Product finalProduct = new Product(product.getId(), product.getName(), finalPrice);

        return repository.save(finalProduct)
                .onItem().call(saved -> messageBrokerPort.sendMessage("products-out", new ProductCreatedEvent(saved.getId(), saved.getName(), saved.getPrice())));
    }
}