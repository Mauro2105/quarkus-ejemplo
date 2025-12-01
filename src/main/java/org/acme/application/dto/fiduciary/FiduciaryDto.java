package org.acme.application.dto.fiduciary;

import java.time.LocalDateTime;

/**
 * 📤 APPLICATION DTO - FiduciaryDto
 * 
 * ¿QUÉ ES UN DTO (Data Transfer Object)?
 * - Objeto para TRANSFERIR datos entre capas
 * - OUTPUT: Lo que el sistema DEVUELVE al cliente
 * - Sin lógica de negocio, solo datos
 * 
 * DTO vs DOMAIN MODEL:
 * ┌──────────────────────────────────────────────────────┐
 * │ DTO                    │ DOMAIN MODEL                │
 * ├──────────────────────────────────────────────────────┤
 * │ Solo datos             │ Datos + Lógica de negocio   │
 * │ Para comunicación      │ Para el núcleo del negocio  │
 * │ Puede tener campos     │ Modelo puro del negocio     │
 * │ calculados/agregados   │                             │
 * │ Application Layer      │ Domain Layer                │
 * └──────────────────────────────────────────────────────┘
 * 
 * ¿POR QUÉ NO DEVOLVER EL DOMAIN MODEL DIRECTAMENTE?
 * - ❌ Acopla el API con el dominio
 * - ❌ Cambios en el dominio afectan el API
 * - ❌ Expone información sensible
 * - ✅ DTO permite personalizar la respuesta
 * - ✅ Puedes agregar campos calculados
 * - ✅ Ocultas detalles internos
 * 
 * EJEMPLO DE RESPONSE:
 * GET /fiduciary/1
 * {
 *   "id": 1,
 *   "transactionId": "TXN-123456",
 *   "accountNumber": "1234567890",
 *   "amount": 15000.50,
 *   "fullCustomerName": "Juan Pérez",  ← CAMPO TRANSFORMADO
 *   "bankName": "Banco Nacional",
 *   "estado": "SUCCESS",
 *   "createdAt": "2025-12-01T10:30:00"
 * }
 * 
 * FLUJO:
 * Domain Model → Mapper → DTO → JSON Response → Cliente
 */
public class FiduciaryDto {
    
    private Long id;
    private String transactionId;
    private String accountNumber;
    private Double amount;
    private String fullCustomerName;  // ⭐ Campo TRANSFORMADO (firstName + lastName)
    private String bankName;
    private String source;
    private String estado;
    private LocalDateTime createdAt;

    public FiduciaryDto() {
    }

    public FiduciaryDto(Long id, String transactionId, String accountNumber, Double amount,
                        String fullCustomerName, String bankName, String source, String estado,
                        LocalDateTime createdAt) {
        this.id = id;
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.fullCustomerName = fullCustomerName;
        this.bankName = bankName;
        this.source = source;
        this.estado = estado;
        this.createdAt = createdAt;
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

    /**
     * 🔄 CAMPO TRANSFORMADO
     * 
     * En lugar de devolver firstName y lastName por separado,
     * devolvemos el nombre completo ya combinado.
     * 
     * BENEFICIO:
     * - El cliente no necesita hacer la concatenación
     * - Simplifica el frontend
     * - Consistencia en la presentación
     */
    public String getFullCustomerName() {
        return fullCustomerName;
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // ============================================
    // SETTERS (para MapStruct)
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

    public void setFullCustomerName(String fullCustomerName) {
        this.fullCustomerName = fullCustomerName;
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

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
