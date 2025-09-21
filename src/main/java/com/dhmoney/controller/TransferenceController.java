package com.dhmoney.controller;

import com.dhmoney.dto.TransferenceRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.service.AccountService;
import com.dhmoney.service.JwtService;
import com.dhmoney.service.TransferenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Transferences", description = "Transference management API")
public class TransferenceController {
    
    private final TransferenceService transferenceService;
    private final AccountService accountService;
    private final JwtService jwtService;
    
    @PostMapping("/{accountId}/transferences")
    @Operation(summary = "Create transference", description = "Create a new transference for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<TransactionResponse> createTransference(
            @PathVariable Long accountId,
            @Valid @RequestBody TransferenceRequest request,
            HttpServletRequest httpRequest) {
        Long authenticatedUserId = getAuthenticatedUserId(httpRequest);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        TransactionResponse response = transferenceService.createTransference(accountId, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{accountId}/transferences")
    @Operation(summary = "Get transferences", description = "Get all transferences for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<TransactionResponse>> getTransferences(@PathVariable Long accountId, HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        List<TransactionResponse> transferences = transferenceService.getTransferencesByAccountId(accountId);
        return ResponseEntity.ok(transferences);
    }
    
    private Long getAuthenticatedUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String jwt = authHeader.substring(7);
            return jwtService.extractUserId(jwt);
        }
        throw new RuntimeException("No valid authentication token found");
    }
}