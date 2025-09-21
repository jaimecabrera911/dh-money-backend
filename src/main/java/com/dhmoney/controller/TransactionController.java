package com.dhmoney.controller;

import com.dhmoney.dto.TransactionRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.service.AccountService;
import com.dhmoney.service.JwtService;
import com.dhmoney.service.TransactionService;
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
@Tag(name = "Transactions", description = "Transaction management API")
public class TransactionController {
    
    private final TransactionService transactionService;
    private final AccountService accountService;
    private final JwtService jwtService;
    
    @PostMapping("/{accountId}/transactions")
    @Operation(summary = "Create transaction", description = "Create a new transaction for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<TransactionResponse> createTransaction(
            @PathVariable Long accountId,
            @Valid @RequestBody TransactionRequest request,
            HttpServletRequest httpRequest) {
        Long authenticatedUserId = getAuthenticatedUserId(httpRequest);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        TransactionResponse response = transactionService.createTransaction(accountId, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{accountId}/transactions/{transactionId}")
    @Operation(summary = "Get transaction", description = "Get a specific transaction by ID")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<TransactionResponse> getTransaction(
            @PathVariable Long accountId,
            @PathVariable Long transactionId,
            HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        TransactionResponse response = transactionService.getTransaction(accountId, transactionId);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{accountId}/transactions")
    @Operation(summary = "Get last transactions", description = "Get the last 5 transactions for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<TransactionResponse>> getLastTransactions(
            @PathVariable Long accountId,
            HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        List<TransactionResponse> transactions = transactionService.getLastTransactions(accountId, 5);
        return ResponseEntity.ok(transactions);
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