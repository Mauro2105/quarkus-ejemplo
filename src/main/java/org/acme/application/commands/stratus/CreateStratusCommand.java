package org.acme.application.commands.stratus;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.util.HashMap;
import java.util.Map;

public class CreateStratusCommand {
    @JsonProperty("C07500")
    private String transactionId;
    
    @JsonProperty("C07545")
    private String accountNumber;
    
    @JsonProperty("C07503")
    private Double amount;
    
    @JsonProperty("C07518")
    private String merchantName;
    
    @JsonProperty("fuente")
    private String source;
    
    @JsonProperty("estado")
    private String estado;

    public CreateStratusCommand() {
    }

    // Getters
    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Double getAmount() {
        return amount != null ? amount : 0.0;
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

    public String getRawDataAsJson() {
        try {
            Map<String, Object> rawData = new HashMap<>();
            rawData.put("C07500", transactionId);
            rawData.put("C07545", accountNumber);
            rawData.put("C07503", amount);
            rawData.put("C07518", merchantName);
            rawData.put("fuente", source);
            rawData.put("estado", estado);
            
            ObjectMapper mapper = new ObjectMapper();
            return mapper.writeValueAsString(rawData);
        } catch (JsonProcessingException e) {
            return "{}";
        }
    }

    // Setters para Jackson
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
}
