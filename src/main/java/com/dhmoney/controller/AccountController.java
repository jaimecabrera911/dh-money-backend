package com.dhmoney.controller;

import com.dhmoney.dto.AccountResponse;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.service.AccountService;
import com.dhmoney.service.JwtService;
import com.dhmoney.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts", description = "Account management API")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {
    
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final JwtService jwtService;
    
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get accounts by user ID", description = "Retrieve all accounts for a specific user")
    public ResponseEntity<List<AccountResponse>> getAccountsByUserId(@PathVariable Long userId, HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        List<AccountResponse> accounts = accountService.getAccountsByUserId(userId, authenticatedUserId);
        return ResponseEntity.ok(accounts);
    }
    
    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID", description = "Retrieve account details by account ID")
    public ResponseEntity<AccountResponse> getAccountById(@PathVariable Long id, HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        AccountResponse account = accountService.getAccountById(id, authenticatedUserId);
        return ResponseEntity.ok(account);
    }
    
    @GetMapping("/{id}/activity")
    @Operation(summary = "Get account activity", description = "Retrieve all transactions for an account ordered from most recent to oldest")
    public ResponseEntity<List<TransactionResponse>> getAccountActivity(@PathVariable Long id, HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        accountService.validateAccountOwnership(id, authenticatedUserId);
        List<TransactionResponse> activity = transactionService.getAllTransactionsByAccountId(id);
        return ResponseEntity.ok(activity);
    }
    
    @GetMapping("/{id}/activity/{transactionId}")
    @Operation(summary = "Get transaction detail", description = "Retrieve specific transaction details by transaction ID")
    public ResponseEntity<TransactionResponse> getTransactionDetail(@PathVariable Long id, @PathVariable Long transactionId, HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        accountService.validateAccountOwnership(id, authenticatedUserId);
        TransactionResponse transaction = transactionService.getTransaction(id, transactionId);
        return ResponseEntity.ok(transaction);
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