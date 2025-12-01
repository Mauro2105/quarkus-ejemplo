package org.acme.infrastructure.adapter.persistence.banking;

import org.acme.domain.model.banking.BankingTransaction;
import org.mapstruct.Mapper;

@Mapper(componentModel = "cdi")
public interface BankingMapper {
    BankingTransaction toDomain(BankingEntity entity);
    BankingEntity toEntity(BankingTransaction domain);
}
