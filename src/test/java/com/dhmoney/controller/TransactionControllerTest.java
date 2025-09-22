package com.dhmoney.controller;

import com.dhmoney.config.TestSecurityConfig;
import com.dhmoney.dto.DepositRequest;
import com.dhmoney.dto.TransactionRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.dto.TransferenceRequest;
import com.dhmoney.service.AccountService;
import com.dhmoney.service.JwtService;
import com.dhmoney.service.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TransactionController.class)
@Import(TestSecurityConfig.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TransactionService transactionService;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private JwtService jwtService;

    @Autowired
    private ObjectMapper objectMapper;

    private TransactionRequest transactionRequest;
    private TransactionResponse transactionResponse;

    @BeforeEach
    void setUp() {
        transactionRequest = new TransactionRequest();
        transactionRequest.setAmount(new BigDecimal("100.00"));
        transactionRequest.setDescription("Test transaction");

        transactionResponse = new TransactionResponse(
                1L, new BigDecimal("100.00"), "2024-01-01T10:00:00",
                "Test transaction", "destination", 1L, "origin", "INCOME"
        );
    }

    @Test
    void createTransaction_Success() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.createTransaction(eq(1L), any(TransactionRequest.class)))
                .thenReturn(transactionResponse);

        // When & Then
        mockMvc.perform(post("/api/accounts/1/transactions")
                .header("Authorization", "Bearer valid-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account_id").value(1L))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.description").value("Test transaction"));

        verify(accountService).validateAccountOwnership(1L, 1L);
        verify(transactionService).createTransaction(eq(1L), any(TransactionRequest.class));
    }

    @Test
    void createTransaction_AccessDenied() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(2L);
        doThrow(new RuntimeException("Access denied"))
                .when(accountService).validateAccountOwnership(1L, 2L);

        // When & Then
        mockMvc.perform(post("/api/accounts/1/transactions")
                .header("Authorization", "Bearer valid-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionRequest)))
                .andExpect(status().isInternalServerError());

        verify(accountService).validateAccountOwnership(1L, 2L);
        verify(transactionService, never()).createTransaction(anyLong(), any(TransactionRequest.class));
    }

    @Test
    void getTransaction_Success() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getTransaction(1L, 1L)).thenReturn(transactionResponse);

        // When & Then
        mockMvc.perform(get("/api/accounts/1/transactions/1")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account_id").value(1L))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.description").value("Test transaction"));

        verify(accountService).validateAccountOwnership(1L, 1L);
        verify(transactionService).getTransaction(1L, 1L);
    }

    @Test
    void getLastTransactions_Success() throws Exception {
        // Given
        List<TransactionResponse> transactions = Arrays.asList(transactionResponse);
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getLastTransactions(1L, 5)).thenReturn(transactions);

        // When & Then
        mockMvc.perform(get("/api/accounts/1/transactions")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].account_id").value(1L))
                .andExpect(jsonPath("$[0].amount").value(100.00))
                .andExpect(jsonPath("$[0].description").value("Test transaction"));

        verify(accountService).validateAccountOwnership(1L, 1L);
        verify(transactionService).getLastTransactions(1L, 5);
    }

    @Test
    void createTransaction_InvalidRequest() throws Exception {
        // Given
        TransactionRequest invalidRequest = new TransactionRequest();
        // Missing required fields

        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.createTransaction(eq(1L), any(TransactionRequest.class)))
                .thenReturn(transactionResponse);

        // When & Then
        mockMvc.perform(post("/api/accounts/1/transactions")
                .header("Authorization", "Bearer valid-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isOk());

        verify(transactionService).createTransaction(eq(1L), any(TransactionRequest.class));
    }

    @Test
    void getTransaction_TransactionNotFound() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getTransaction(1L, 999L))
                .thenThrow(new RuntimeException("Transaction not found"));

        // When & Then
        mockMvc.perform(get("/api/accounts/1/transactions/999")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isInternalServerError());

        verify(transactionService).getTransaction(1L, 999L);
    }

    @Test
    void getLastTransactions_EmptyList() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getLastTransactions(1L, 5)).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/accounts/1/transactions")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(transactionService).getLastTransactions(1L, 5);
    }

    @Test
    void createTransaction_MissingAuthorizationHeader() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/accounts/1/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(transactionRequest)))
                .andExpect(status().isInternalServerError());

        verify(transactionService, never()).createTransaction(anyLong(), any(TransactionRequest.class));
    }
}