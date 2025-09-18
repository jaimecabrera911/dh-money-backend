package com.dhmoney.controller;

import com.dhmoney.dto.AuthRequest;
import com.dhmoney.dto.AuthResponse;
import com.dhmoney.dto.LoginRequest;
import com.dhmoney.dto.LogoutResponse;
import com.dhmoney.dto.RegisterResponse;
import com.dhmoney.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication API")
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Create a new user account with associated bank account")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody AuthRequest request) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT token")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        String token = authService.authenticate(request);
        return ResponseEntity.ok(new AuthResponse(token));
    }
    
    @PostMapping("/logout")
    @Operation(summary = "User logout", description = "Logout user (client-side token invalidation)")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<LogoutResponse> logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7); // Remove "Bearer " prefix
        return ResponseEntity.ok(new LogoutResponse("Logout successful", token));
    }
}