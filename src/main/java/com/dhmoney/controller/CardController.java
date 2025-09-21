package com.dhmoney.controller;

import com.dhmoney.dto.CardRequest;
import com.dhmoney.dto.CardResponse;
import com.dhmoney.service.AccountService;
import com.dhmoney.service.CardService;
import com.dhmoney.service.JwtService;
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
@Tag(name = "Cards", description = "Card management API")
public class CardController {
    
    private final CardService cardService;
    private final AccountService accountService;
    private final JwtService jwtService;
    
    @PostMapping("/{accountId}/cards")
    @Operation(summary = "Create card", description = "Create a new card for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CardResponse> createCard(
            @PathVariable Long accountId,
            @Valid @RequestBody CardRequest request,
            HttpServletRequest httpRequest) {
        Long authenticatedUserId = getAuthenticatedUserId(httpRequest);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        CardResponse response = cardService.createCard(accountId, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/{accountId}/cards")
    @Operation(summary = "Get cards", description = "Get all cards for an account")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<List<CardResponse>> getCards(@PathVariable Long accountId, HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        List<CardResponse> cards = cardService.getCardsByAccountId(accountId);
        return ResponseEntity.ok(cards);
    }
    
    @GetMapping("/{accountId}/cards/{cardId}")
    @Operation(summary = "Get card", description = "Get a specific card by ID")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<CardResponse> getCard(
            @PathVariable Long accountId,
            @PathVariable Long cardId,
            HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        CardResponse card = cardService.getCardById(accountId, cardId);
        return ResponseEntity.ok(card);
    }
    
    @DeleteMapping("/{accountId}/cards/{cardId}")
    @Operation(summary = "Delete card", description = "Delete a specific card by ID")
    @SecurityRequirement(name = "bearerAuth")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long accountId,
            @PathVariable Long cardId,
            HttpServletRequest request) {
        Long authenticatedUserId = getAuthenticatedUserId(request);
        accountService.validateAccountOwnership(accountId, authenticatedUserId);
        cardService.deleteCard(accountId, cardId);
        return ResponseEntity.noContent().build();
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