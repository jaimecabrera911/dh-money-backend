package com.dhmoney.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterResponse {
    private Long account_id;
    private String email;
    private Long user_id;
}