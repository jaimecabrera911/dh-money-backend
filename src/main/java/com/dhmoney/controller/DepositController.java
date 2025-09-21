package com.dhmoney.controller;

import com.dhmoney.dto.DepositRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.service.AccountService;
import com.dhmoney.service.DepositService;
import com.dhmoney.service.JwtService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Deposits", description = "Deposit management API")
public class DepositController {
    
    private final DepositService depositService;
    private final AccountService accountService;
    private final JwtService jwtService;
    
    @PostMapping("/{accountId}/deposits")
    @Operation(summary = "Create deposit", description = "Create a new deposit for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<TransactionResponse> createDeposit(
            @PathVariable Long accountId,
            @Valid @RequestBody DepositRequest request,
            HttpServletRequest httpRequest) {
        Long authenticatedUserId = getAuthenticatedUserId(httpRequest);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        TransactionResponse response = depositService.createDeposit(accountId, request);
        return ResponseEntity.ok(response);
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