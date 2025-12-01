package org.acme.application.mapper;

import org.acme.application.dto.banking.BankingDto;
import org.acme.domain.model.banking.BankingTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.Duration;

@Mapper(componentModel = "cdi")
public interface BankingApplicationMapper {

    @Mapping(target = "transactionSummary", expression = "java(transaction.getTransactionSummary())")
    @Mapping(target = "processingTimeMs", expression = "java(calculateProcessingTime(transaction))")
    BankingDto toDto(BankingTransaction transaction);

    default Long calculateProcessingTime(BankingTransaction transaction) {
        if (transaction.getCreatedAt() != null && transaction.getProcessedAt() != null) {
            return Duration.between(transaction.getCreatedAt(), transaction.getProcessedAt()).toMillis();
        }
        return null;
    }
}
