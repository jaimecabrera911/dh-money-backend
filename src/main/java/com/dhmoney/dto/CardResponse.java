package com.dhmoney.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CardResponse {
    private Long id;
    
    @JsonProperty("account_id")
    private Long accountId;
    
    @JsonProperty("number_id")
    private Integer numberId;
    
    @JsonProperty("first_last_name")
    private String firstLastName;
    
    private Integer cod;
    
    @JsonProperty("expiration_date")
    private String expirationDate;
}