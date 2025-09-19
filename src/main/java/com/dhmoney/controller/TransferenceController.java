package com.dhmoney.controller;

import com.dhmoney.dto.TransferenceRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.service.TransferenceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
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
    
    @PostMapping("/{accountId}/transferences")
    @Operation(summary = "Create transference", description = "Create a new transference for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<TransactionResponse> createTransference(
            @PathVariable Long accountId,
            @Valid @RequestBody TransferenceRequest request) {
        TransactionResponse response = transferenceService.createTransference(accountId, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{accountId}/transferences")
    @Operation(summary = "Get transferences", description = "Get all transferences for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<TransactionResponse>> getTransferences(@PathVariable Long accountId) {
        List<TransactionResponse> transferences = transferenceService.getTransferencesByAccountId(accountId);
        return ResponseEntity.ok(transferences);
    }
}