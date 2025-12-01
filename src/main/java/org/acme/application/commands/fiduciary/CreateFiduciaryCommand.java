package org.acme.application.commands.fiduciary;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.HashMap;
import java.util.Map;

/**
 * 📨 APPLICATION COMMAND - CreateFiduciaryCommand
 * 
 * ¿QUÉ ES UN COMMAND?
 * - Representa una INTENCIÓN de cambiar el estado del sistema
 * - Tiempo FUTURO/IMPERATIVO: "Create", "Update", "Delete"
 * - INPUT: Lo que RECIBE el sistema desde fuera (API REST)
 * 
 * COMMAND vs DTO:
 * ┌──────────────────────────────────────────────────┐
 * │ COMMAND              │ DTO                       │
 * ├──────────────────────────────────────────────────┤
 * │ INPUT (entrada)      │ OUTPUT (salida)           │
 * │ "Quiero crear..."    │ "Aquí está el resultado"  │
 * │ Puede fallar         │ Ya fue procesado          │
 * │ API REST → Sistema   │ Sistema → API REST        │
 * └──────────────────────────────────────────────────┘
 * 
 * ¿POR QUÉ JsonProperty?
 * - El cliente envía campos con nombres específicos (ej: F01100, F01200)
 * - Jackson mapea automáticamente JSON → Command
 * 
 * EJEMPLO DE REQUEST:
 * POST /fiduciary
 * {
 *   "F01100": "TXN-123456",
 *   "F01200": "1234567890",
 *   "F01300": 15000.50,
 *   "F01400": "Juan",
 *   "F01500": "Pérez",
 *   "F01600": "Banco Nacional",
 *   "fuente": "Fiduciaria",
 *   "estado": "SUCCESS"
 * }
 * 
 * ARQUITECTURA:
 * 
 * HTTP Request → Command → UseCase → Domain → Infrastructure
 *      ↓
 * CreateFiduciaryCommand (ESTE ARCHIVO)
 */
public class CreateFiduciaryCommand {
    
    @JsonProperty("F01100")
    private String transactionId;
    
    @JsonProperty("F01200")
    private String accountNumber;
    
    @JsonProperty("F01300")
    private Double amount;
    
    @JsonProperty("F01400")
    private String firstName;
    
    @JsonProperty("F01500")
    private String lastName;
    
    @JsonProperty("F01600")
    private String bankName;
    
    @JsonProperty("fuente")
    private String source;
    
    @JsonProperty("estado")
    private String estado;

    // Almacena TODO el JSON original (para auditoría)
    private Map<String, Object> rawData = new HashMap<>();

    public CreateFiduciaryCommand() {
    }

    // ============================================
    // GETTERS
    // ============================================

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Double getAmount() {
        return amount != null ? amount : 0.0;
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

    public Map<String, Object> getRawData() {
        return rawData;
    }

    // ============================================
    // SETTERS (para Jackson)
    // ============================================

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

    public void setRawData(Map<String, Object> rawData) {
        this.rawData = rawData;
    }

    /**
     * Método estático para crear el command desde un Map genérico
     * 
     * ¿POR QUÉ?
     * - El cliente puede enviar 100+ campos
     * - Solo extraemos los que necesitamos
     * - Guardamos TODO el JSON original
     * 
     * @param data Map con todos los campos del request
     * @return Command con campos extraídos + rawData completo
     */
    public static CreateFiduciaryCommand fromMap(Map<String, Object> data) {
        CreateFiduciaryCommand command = new CreateFiduciaryCommand();
        command.setTransactionId((String) data.get("F01100"));
        command.setAccountNumber((String) data.get("F01200"));
        command.setAmount(data.get("F01300") != null ? ((Number) data.get("F01300")).doubleValue() : 0.0);
        command.setFirstName((String) data.get("F01400"));
        command.setLastName((String) data.get("F01500"));
        command.setBankName((String) data.get("F01600"));
        command.setSource((String) data.get("fuente"));
        command.setEstado((String) data.get("estado"));
        command.setRawData(data);
        return command;
    }

    /**
     * Convierte el rawData completo a JSON String
     * 
     * ¿PARA QUÉ?
     * - Se guarda en la BD como texto
     * - Auditoría completa
     * - No perdemos información
     */
    public String getRawDataAsJson() {
        try {
            return new ObjectMapper().writeValueAsString(rawData);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }
}
