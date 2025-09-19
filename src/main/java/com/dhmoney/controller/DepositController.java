package com.dhmoney.controller;

import com.dhmoney.dto.DepositRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.service.DepositService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
    
    @PostMapping("/{accountId}/deposits")
    @Operation(summary = "Create deposit", description = "Create a new deposit for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<TransactionResponse> createDeposit(
            @PathVariable Long accountId,
            @Valid @RequestBody DepositRequest request) {
        TransactionResponse response = depositService.createDeposit(accountId, request);
        return ResponseEntity.ok(response);
    }
}