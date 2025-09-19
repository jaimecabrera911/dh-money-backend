package com.dhmoney.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class TransactionResponse {
    @JsonProperty("account_id")
    private Long accountId;
    private BigDecimal amount;
    private String dated;
    private String description;
    private String destination;
    private Long id;
    private String origin;
    private String type;
}