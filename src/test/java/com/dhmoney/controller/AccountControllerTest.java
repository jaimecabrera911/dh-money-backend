package com.dhmoney.controller;

import com.dhmoney.config.TestSecurityConfig;
import com.dhmoney.dto.AccountResponse;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.service.AccountService;
import com.dhmoney.service.JwtService;
import com.dhmoney.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
@Import(TestSecurityConfig.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AccountService accountService;

    @MockitoBean
    private TransactionService transactionService;

    @MockitoBean
    private JwtService jwtService;

    private AccountResponse accountResponse;
    private TransactionResponse transactionResponse;
    private List<AccountResponse> accountList;
    private List<TransactionResponse> transactionList;

    @BeforeEach
    void setUp() {
        accountResponse = new AccountResponse(1L, "juan.perez", new BigDecimal("1000.00"), "1234567890123456789012", 1L);
        transactionResponse = new TransactionResponse(1L, new BigDecimal("100.00"), "2024-01-01T10:00:00", "Test transaction", "destination", 1L, "origin", "INCOME");
        accountList = Arrays.asList(accountResponse);
        transactionList = Arrays.asList(transactionResponse);
    }

    @Test
    void getAccountsByUserId_Success() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        when(accountService.getAccountsByUserId(1L, 1L)).thenReturn(accountList);

        // When & Then
        mockMvc.perform(get("/api/accounts/user/1")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L))
                .andExpect(jsonPath("$[0].alias").value("juan.perez"))
                .andExpect(jsonPath("$[0].availableAmount").value(1000.00))
                .andExpect(jsonPath("$[0].cvu").value("1234567890123456789012"))
                .andExpect(jsonPath("$[0].userId").value(1L));

        verify(accountService).getAccountsByUserId(1L, 1L);
    }

    @Test
    void getAccountsByUserId_AccessDenied() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(2L);
        when(accountService.getAccountsByUserId(1L, 2L))
                .thenThrow(new RuntimeException("Access denied"));

        // When & Then
        mockMvc.perform(get("/api/accounts/user/1")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isInternalServerError());

        verify(accountService).getAccountsByUserId(1L, 2L);
    }

    @Test
    void getAccountById_Success() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        when(accountService.getAccountById(1L, 1L)).thenReturn(accountResponse);

        // When & Then
        mockMvc.perform(get("/api/accounts/1")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.alias").value("juan.perez"))
                .andExpect(jsonPath("$.availableAmount").value(1000.00));

        verify(accountService).getAccountById(1L, 1L);
    }

    @Test
    void getAccountById_AccountNotFound() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        when(accountService.getAccountById(999L, 1L))
                .thenThrow(new RuntimeException("Account not found"));

        // When & Then
        mockMvc.perform(get("/api/accounts/999")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isInternalServerError());

        verify(accountService).getAccountById(999L, 1L);
    }

    @Test
    void getAccountActivity_Success() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getAllTransactionsByAccountId(1L)).thenReturn(transactionList);

        // When & Then
        mockMvc.perform(get("/api/accounts/1/activity")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].account_id").value(1L))
                .andExpect(jsonPath("$[0].amount").value(100.00))
                .andExpect(jsonPath("$[0].description").value("Test transaction"));

        verify(accountService).validateAccountOwnership(1L, 1L);
        verify(transactionService).getAllTransactionsByAccountId(1L);
    }

    @Test
    void getAccountActivity_AccessDenied() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(2L);
        doThrow(new RuntimeException("Access denied"))
                .when(accountService).validateAccountOwnership(1L, 2L);

        // When & Then
        mockMvc.perform(get("/api/accounts/1/activity")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isInternalServerError());

        verify(accountService).validateAccountOwnership(1L, 2L);
        verify(transactionService, never()).getAllTransactionsByAccountId(anyLong());
    }

    @Test
    void getTransactionDetail_Success() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getTransaction(1L, 1L)).thenReturn(transactionResponse);

        // When & Then
        mockMvc.perform(get("/api/accounts/1/activity/1")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.account_id").value(1L))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.description").value("Test transaction"));

        verify(accountService).validateAccountOwnership(1L, 1L);
        verify(transactionService).getTransaction(1L, 1L);
    }

    @Test
    void getTransactionDetail_TransactionNotFound() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getTransaction(1L, 999L))
                .thenThrow(new RuntimeException("Transaction not found"));

        // When & Then
        mockMvc.perform(get("/api/accounts/1/activity/999")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isInternalServerError());

        verify(accountService).validateAccountOwnership(1L, 1L);
        verify(transactionService).getTransaction(1L, 999L);
    }

    @Test
    void getAccountsByUserId_MissingAuthorizationHeader() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/accounts/user/1"))
                .andExpect(status().isInternalServerError());

        verify(accountService, never()).getAccountsByUserId(anyLong(), anyLong());
    }

    @Test
    void getAccountById_InvalidToken() throws Exception {
        // Given
        when(jwtService.extractUserId("invalid-token"))
                .thenThrow(new RuntimeException("Invalid token"));

        // When & Then
        mockMvc.perform(get("/api/accounts/1")
                .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isInternalServerError());

        verify(accountService, never()).getAccountById(anyLong(), anyLong());
    }

    @Test
    void getAccountActivity_EmptyList() throws Exception {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getAllTransactionsByAccountId(1L)).thenReturn(Arrays.asList());

        // When & Then
        mockMvc.perform(get("/api/accounts/1/activity")
                .header("Authorization", "Bearer valid-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(transactionService).getAllTransactionsByAccountId(1L);
    }
}