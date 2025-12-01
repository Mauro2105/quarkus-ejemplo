package org.acme.infrastructure.adapter.persistence.stratus;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stratus_transactions")
public class StratusEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    
    @Column(name = "transaction_id")
    public String transactionId;
    
    @Column(name = "account_number")
    public String accountNumber;
    
    @Column(name = "amount")
    public Double amount;
    
    @Column(name = "merchant_name", length = 500)
    public String merchantName;
    
    @Column(name = "source")
    public String source;
    
    @Column(name = "estado")
    public String estado;
    
    @Column(name = "raw_data", columnDefinition = "TEXT")
    public String rawData;
    
    @Column(name = "created_at")
    public LocalDateTime createdAt;
}
