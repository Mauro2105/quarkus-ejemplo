package org.acme.infrastructure.adapter.persistence.stratus;

import org.acme.domain.model.stratus.StratusTransaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta")
public interface StratusMapper {
    StratusTransaction toDomain(StratusEntity entity);
    StratusEntity toEntity(StratusTransaction domain);
}
