package com.dhmoney.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Data
public class Transaction {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "account_id", nullable = false)
    private Long accountId;
    
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    
    @Column(nullable = false)
    private LocalDateTime dated;
    
    @Column(nullable = false)
    private String description;
    
    @Column(nullable = false)
    private String destination;
    
    @Column(nullable = false)
    private String origin;
    
    @Column(nullable = false)
    private String type;
}