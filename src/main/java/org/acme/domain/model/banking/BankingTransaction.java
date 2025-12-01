package org.acme.domain.model.banking;

import java.time.LocalDateTime;

/**
 * 🏦 DOMAIN MODEL - BankingTransaction
 * 
 * Modelo de negocio para transacciones bancarias.
 * 
 * Este modelo será usado para demostrar:
 * - Reactividad vs Bloqueante
 * - Visualización de threads
 * - Performance bajo carga
 */
public class BankingTransaction {
    private Long id;
    private String transactionId;
    private String accountFrom;
    private String accountTo;
    private Double amount;
    private String transactionType; // TRANSFER, PAYMENT, WITHDRAWAL
    private String status; // PENDING, SUCCESS, FAILED
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime processedAt;

    public BankingTransaction() {
    }

    public BankingTransaction(Long id, String transactionId, String accountFrom, String accountTo,
                             Double amount, String transactionType, String status, String description,
                             LocalDateTime createdAt, LocalDateTime processedAt) {
        this.id = id;
        this.transactionId = transactionId;
        this.accountFrom = accountFrom;
        this.accountTo = accountTo;
        this.amount = amount;
        this.transactionType = transactionType;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
        this.processedAt = processedAt;
    }

    // Business logic
    public boolean isSuccess() {
        return "SUCCESS".equalsIgnoreCase(this.status);
    }

    public boolean isPending() {
        return "PENDING".equalsIgnoreCase(this.status);
    }

    public boolean isFailed() {
        return "FAILED".equalsIgnoreCase(this.status);
    }

    public String getTransactionSummary() {
        return String.format("%s: %s → %s ($%.2f)", 
            transactionType, accountFrom, accountTo, amount);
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

    public String getAccountFrom() {
        return accountFrom;
    }

    public void setAccountFrom(String accountFrom) {
        this.accountFrom = accountFrom;
    }

    public String getAccountTo() {
        return accountTo;
    }

    public void setAccountTo(String accountTo) {
        this.accountTo = accountTo;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
