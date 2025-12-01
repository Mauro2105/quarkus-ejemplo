package org.acme.domain.model.fiduciary;

import java.time.LocalDateTime;

/**
 * 🎯 DOMAIN MODEL - FiduciaryTransaction
 * 
 * Esta es una entidad del DOMINIO (núcleo del negocio).
 * 
 * ¿QUÉ ES?
 * - Representa una transacción fiduciaria en el sistema
 * - Es una entidad PURA sin dependencias de frameworks
 * 
 * ¿POR QUÉ ESTÁ AQUÍ?
 * - Aislamiento del negocio: El dominio NO depende de BD, APIs, Kafka, etc.
 * - Reutilizable: Puede usarse en cualquier contexto (API, Kafka, Batch)
 * 
 * REGLAS DE NEGOCIO:
 * - isSuccess(): Determina si la transacción fue exitosa
 * - isFailure(): Determina si la transacción falló
 * - getFullCustomerName(): TRANSFORMACIÓN - combina firstName + lastName
 */
public class FiduciaryTransaction {
    private Long id;
    private String transactionId;
    private String accountNumber;
    private Double amount;
    private String firstName;      // Campo original 1
    private String lastName;       // Campo original 2
    private String bankName;
    private String source;
    private String estado;         // SUCCESS or FAILURE
    private String rawData;        // JSON completo almacenado
    private LocalDateTime createdAt;

    public FiduciaryTransaction() {
    }

    public FiduciaryTransaction(Long id, String transactionId, String accountNumber, Double amount,
                                String firstName, String lastName, String bankName, String source,
                                String estado, String rawData, LocalDateTime createdAt) {
        this.id = id;
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.firstName = firstName;
        this.lastName = lastName;
        this.bankName = bankName;
        this.source = source;
        this.estado = estado;
        this.rawData = rawData;
        this.createdAt = createdAt;
    }

    // ============================================
    // LÓGICA DE NEGOCIO (Business Logic)
    // ============================================

    /**
     * 🔄 TRANSFORMACIÓN ETL (Extract-Transform-Load)
     * 
     * Combina firstName + lastName en un solo campo.
     * 
     * EJEMPLO:
     * - firstName: "Juan"
     * - lastName: "Pérez"
     * - Resultado: "Juan Pérez"
     * 
     * ¿POR QUÉ AQUÍ?
     * - Es lógica de negocio pura
     * - No depende de frameworks
     * - Reutilizable en cualquier capa
     */
    public String getFullCustomerName() {
        if (firstName == null && lastName == null) {
            return "";
        }
        if (firstName == null) {
            return lastName;
        }
        if (lastName == null) {
            return firstName;
        }
        return firstName + " " + lastName;
    }

    /**
     * Determina si la transacción fue exitosa
     */
    public boolean isSuccess() {
        return "SUCCESS".equalsIgnoreCase(this.estado);
    }

    /**
     * Determina si la transacción falló
     */
    public boolean isFailure() {
        return "FAILURE".equalsIgnoreCase(this.estado);
    }

    // ============================================
    // GETTERS
    // ============================================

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

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getBankName() {
        return bankName;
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

    // ============================================
    // SETTERS (para MapStruct y frameworks)
    // ============================================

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

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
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
