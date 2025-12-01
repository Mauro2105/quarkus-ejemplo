package org.acme.domain.model.stratus;

import java.time.LocalDateTime;

public class StratusTransaction {
    private Long id;
    private String transactionId;
    private String accountNumber;
    private Double amount;
    private String merchantName;
    private String source;
    private String estado; // SUCCESS or FAILURE
    private String rawData; // JSON completo almacenado
    private LocalDateTime createdAt;

    public StratusTransaction() {
    }

    public StratusTransaction(Long id, String transactionId, String accountNumber, Double amount, 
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

    public boolean isSuccess() {
        return "SUCCESS".equalsIgnoreCase(this.estado);
    }

    public boolean isFailure() {
        return "FAILURE".equalsIgnoreCase(this.estado);
    }

    // Setters for MapStruct
    public void setId(Long id) {
        this.id = id;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public void setMerchantName(String merchantName) {
        this.merchantName = merchantName;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setRawData(String rawData) {
        this.rawData = rawData;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
