package com.dhmoney.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CardRequest {
    private Integer cod;
    
    @JsonProperty("expiration_date")
    private String expirationDate;
    
    @JsonProperty("first_last_name")
    private String firstLastName;
    
    @JsonProperty("number_id")
    private Integer numberId;
}