package com.dhmoney.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class AuthRequest {
    @NotBlank
    private String firstname;
    
    @NotBlank
    private String lastname;
    
    @NotBlank
    private String dni;
    
    @Email
    @NotBlank
    private String email;
    
    @NotBlank
    private String phone;
    
    @NotBlank
    private String password;
    
    @NotBlank
    private String alias;
}