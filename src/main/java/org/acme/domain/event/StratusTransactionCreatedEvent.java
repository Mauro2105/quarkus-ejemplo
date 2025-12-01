package org.acme.domain.event;

import java.time.LocalDateTime;

public class StratusTransactionCreatedEvent {
    private Long id;
    private String transactionId;
    private String accountNumber;
    private Double amount;
    private String merchantName;
    private String source;
    private String estado;
    private String rawData;
    private LocalDateTime createdAt;

    public StratusTransactionCreatedEvent() {
    }

    public StratusTransactionCreatedEvent(Long id, String transactionId, String accountNumber, Double amount,
                                         String merchantName, String source, String estado, String rawData, LocalDateTime createdAt) {
        this.id = id;
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.merchantName = merchantName;
        this.source = source;
        this.estado = estado;
        this.rawData = rawData;
        this.createdAt = createdAt;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Double getAmount() {
        return amount;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public String getSource() {
        return source;
    }

    public String getEstado() {
        return estado;
    }

    public String getRawData() {
        return rawData;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
