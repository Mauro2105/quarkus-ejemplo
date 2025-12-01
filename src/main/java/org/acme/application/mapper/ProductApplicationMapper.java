package org.acme.application.mapper;

import org.acme.application.dto.products.ProductDto;
import org.acme.domain.model.products.Product;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta")
public interface ProductApplicationMapper {
    ProductDto toDto(Product product);
    Product toDomain(ProductDto dto);
}
