package org.acme.infrastructure.adapter.persistence.banking;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "banking_transactions")
public class BankingEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    
    @Column(name = "transaction_id")
    public String transactionId;
    
    @Column(name = "account_from")
    public String accountFrom;
    
    @Column(name = "account_to")
    public String accountTo;
    
    @Column(name = "amount")
    public Double amount;
    
    @Column(name = "transaction_type")
    public String transactionType;
    
    @Column(name = "status")
    public String status;
    
    @Column(name = "description", length = 500)
    public String description;
    
    @Column(name = "created_at")
    public LocalDateTime createdAt;
    
    @Column(name = "processed_at")
    public LocalDateTime processedAt;
}
