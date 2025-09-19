package com.dhmoney.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "cards")
@Data
public class Card {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "account_id", nullable = false)
    private Long accountId;
    
    @Column(name = "number_id", nullable = false)
    private Integer numberId;
    
    @Column(name = "first_last_name", nullable = false)
    private String firstLastName;
    
    @Column(nullable = false)
    private Integer cod;
    
    @Column(name = "expiration_date", nullable = false)
    private String expirationDate;
}