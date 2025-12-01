package org.acme.application.mapper;

import org.acme.application.dto.stratus.StratusDto;
import org.acme.domain.model.stratus.StratusTransaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "jakarta")
public interface StratusApplicationMapper {
    StratusDto toDto(StratusTransaction transaction);
    StratusTransaction toDomain(StratusDto dto);
}
