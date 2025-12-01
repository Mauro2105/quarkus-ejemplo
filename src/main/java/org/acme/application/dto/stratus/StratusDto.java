package org.acme.application.dto.stratus;

import java.time.LocalDateTime;

public class StratusDto {
    private Long id;
    private String transactionId;
    private String accountNumber;
    private Double amount;
    private String merchantName;
    private String source;
    private String estado;
    private String rawData;
    private LocalDateTime createdAt;

    public StratusDto() {
    }

    public StratusDto(Long id, String transactionId, String accountNumber, Double amount,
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

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getMerchantName() {
        return merchantName;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getRawData() {
        return rawData;
    }

    public void setRawData(String rawData) {
        this.rawData = rawData;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
