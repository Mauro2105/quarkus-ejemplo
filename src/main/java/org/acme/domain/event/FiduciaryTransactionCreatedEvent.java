package org.acme.domain.event;

import java.time.LocalDateTime;

/**
 * 🎪 DOMAIN EVENT - FiduciaryTransactionCreatedEvent
 * 
 * ¿QUÉ ES UN DOMAIN EVENT?
 * - Representa un HECHO que YA OCURRIÓ en el dominio
 * - Tiempo pasado: "TransactionCreated" (ya se creó)
 * - Inmutable: No se puede modificar después de crearse
 * 
 * ¿PARA QUÉ SIRVE?
 * - Comunicar cambios a otros sistemas (Kafka, microservicios)
 * - Desacoplar componentes (quien lo envía no sabe quién lo recibe)
 * - Auditoría y trazabilidad
 * 
 * EVENT vs COMMAND:
 * ┌──────────────────────────────────────────────────────┐
 * │ COMMAND (Petición)      │ EVENT (Hecho)             │
 * ├──────────────────────────────────────────────────────┤
 * │ Tiempo FUTURO           │ Tiempo PASADO              │
 * │ "CreateTransaction"     │ "TransactionCreated"       │
 * │ PUEDE FALLAR            │ YA OCURRIÓ (no falla)      │
 * │ Entrada al sistema      │ Salida del sistema         │
 * └──────────────────────────────────────────────────────┘
 * 
 * FLUJO EN ARQUITECTURA HEXAGONAL:
 * 
 * 1. API REST recibe CreateFiduciaryCommand (INPUT)
 * 2. UseCase crea FiduciaryTransaction (DOMAIN)
 * 3. Repository guarda en BD (INFRASTRUCTURE)
 * 4. UseCase publica FiduciaryTransactionCreatedEvent (OUTPUT)
 * 5. Kafka lo envía a otros sistemas
 * 
 * ¿POR QUÉ EN DOMAIN?
 * - Es parte del lenguaje ubicuo del negocio
 * - No depende de Kafka, HTTP, etc.
 * - Reutilizable en cualquier contexto
 */
public class FiduciaryTransactionCreatedEvent {
    
    private final Long id;
    private final String transactionId;
    private final String accountNumber;
    private final Double amount;
    private final String firstName;
    private final String lastName;
    private final String fullCustomerName;  // ⭐ CAMPO TRANSFORMADO
    private final String bankName;
    private final String source;
    private final String estado;
    private final String rawData;
    private final LocalDateTime createdAt;

    /**
     * Constructor con todos los campos
     * 
     * @param fullCustomerName Campo TRANSFORMADO (firstName + lastName)
     */
    public FiduciaryTransactionCreatedEvent(Long id, String transactionId, String accountNumber,
                                            Double amount, String firstName, String lastName,
                                            String fullCustomerName, String bankName, String source,
                                            String estado, String rawData, LocalDateTime createdAt) {
        this.id = id;
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.firstName = firstName;
        this.lastName = lastName;
        this.fullCustomerName = fullCustomerName;
        this.bankName = bankName;
        this.source = source;
        this.estado = estado;
        this.rawData = rawData;
        this.createdAt = createdAt;
    }

    // ============================================
    // GETTERS (solo lectura - INMUTABILIDAD)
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

    /**
     * 🔄 CAMPO TRANSFORMADO
     * 
     * Este campo es el resultado de combinar firstName + lastName
     * 
     * EJEMPLO ETL:
     * - Input: firstName="Juan", lastName="Pérez"
     * - Transform: fullCustomerName="Juan Pérez"
     * - Output: Se envía a Kafka con el campo transformado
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

    public String getRawData() {
        return rawData;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
