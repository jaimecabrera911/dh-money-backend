package com.dhmoney.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AccountResponse {
    private Long id;
    private String alias;
    private BigDecimal availableAmount;
    private String cvu;
    private Long userId;
    
    public AccountResponse(Long id, String alias, BigDecimal availableAmount, String cvu, Long userId) {
        this.id = id;
        this.alias = alias;
        this.availableAmount = availableAmount;
        this.cvu = cvu;
        this.userId = userId;
    }
}