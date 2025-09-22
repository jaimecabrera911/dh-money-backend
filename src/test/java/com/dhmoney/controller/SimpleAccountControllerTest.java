package com.dhmoney.controller;

import com.dhmoney.dto.AccountResponse;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.service.AccountService;
import com.dhmoney.service.JwtService;
import com.dhmoney.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SimpleAccountControllerTest {

    @Mock
    private AccountService accountService;
    
    @Mock
    private TransactionService transactionService;
    
    @Mock
    private JwtService jwtService;
    
    @InjectMocks
    private AccountController accountController;
    
    private AccountResponse accountResponse;
    private TransactionResponse transactionResponse;
    private MockHttpServletRequest request;

    @BeforeEach
    void setUp() {
        accountResponse = new AccountResponse(1L, "juan.perez", new BigDecimal("1000.00"), "1234567890123456789012", 1L);
        transactionResponse = new TransactionResponse(1L, new BigDecimal("100.00"), "2024-01-01T10:00:00", "Test transaction", "destination", 1L, "origin", "INCOME");
        
        request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer valid-token");
    }

    @Test
    void getAccountsByUserId_Success() {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        when(accountService.getAccountsByUserId(1L, 1L)).thenReturn(Arrays.asList(accountResponse));
        
        // When
        ResponseEntity<List<AccountResponse>> response = accountController.getAccountsByUserId(1L, request);
        
        // Then
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getId());
        assertEquals("juan.perez", response.getBody().get(0).getAlias());
        
        verify(accountService).getAccountsByUserId(1L, 1L);
    }

    @Test
    void getAccountsByUserId_AccessDenied() {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(2L);
        when(accountService.getAccountsByUserId(1L, 2L))
                .thenThrow(new RuntimeException("Access denied"));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountController.getAccountsByUserId(1L, request));
        assertEquals("Access denied", exception.getMessage());
        
        verify(accountService).getAccountsByUserId(1L, 2L);
    }

    @Test
    void getAccountById_Success() {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        when(accountService.getAccountById(1L, 1L)).thenReturn(accountResponse);
        
        // When
        ResponseEntity<AccountResponse> response = accountController.getAccountById(1L, request);
        
        // Then
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("juan.perez", response.getBody().getAlias());
        assertEquals(new BigDecimal("1000.00"), response.getBody().getAvailableAmount());
        
        verify(accountService).getAccountById(1L, 1L);
    }

    @Test
    void getAccountById_AccountNotFound() {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        when(accountService.getAccountById(999L, 1L))
                .thenThrow(new RuntimeException("Account not found"));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountController.getAccountById(999L, request));
        assertEquals("Account not found", exception.getMessage());
        
        verify(accountService).getAccountById(999L, 1L);
    }

    @Test
    void getAccountActivity_Success() {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getAllTransactionsByAccountId(1L)).thenReturn(Arrays.asList(transactionResponse));
        
        // When
        ResponseEntity<List<TransactionResponse>> response = accountController.getAccountActivity(1L, request);
        
        // Then
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getAccountId());
        assertEquals(new BigDecimal("100.00"), response.getBody().get(0).getAmount());
        
        verify(accountService).validateAccountOwnership(1L, 1L);
        verify(transactionService).getAllTransactionsByAccountId(1L);
    }

    @Test
    void getAccountActivity_AccessDenied() {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(2L);
        doThrow(new RuntimeException("Access denied"))
                .when(accountService).validateAccountOwnership(1L, 2L);
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountController.getAccountActivity(1L, request));
        assertEquals("Access denied", exception.getMessage());
        
        verify(accountService).validateAccountOwnership(1L, 2L);
        verify(transactionService, never()).getAllTransactionsByAccountId(anyLong());
    }

    @Test
    void getTransactionDetail_Success() {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getTransaction(1L, 1L)).thenReturn(transactionResponse);
        
        // When
        ResponseEntity<TransactionResponse> response = accountController.getTransactionDetail(1L, 1L, request);
        
        // Then
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getAccountId());
        assertEquals(new BigDecimal("100.00"), response.getBody().getAmount());
        assertEquals("Test transaction", response.getBody().getDescription());
        
        verify(accountService).validateAccountOwnership(1L, 1L);
        verify(transactionService).getTransaction(1L, 1L);
    }

    @Test
    void getTransactionDetail_TransactionNotFound() {
        // Given
        when(jwtService.extractUserId("valid-token")).thenReturn(1L);
        doNothing().when(accountService).validateAccountOwnership(1L, 1L);
        when(transactionService.getTransaction(1L, 999L))
                .thenThrow(new RuntimeException("Transaction not found"));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountController.getTransactionDetail(1L, 999L, request));
        assertEquals("Transaction not found", exception.getMessage());
        
        verify(accountService).validateAccountOwnership(1L, 1L);
        verify(transactionService).getTransaction(1L, 999L);
    }

    @Test
    void getAuthenticatedUserId_InvalidToken() {
        // Given
        MockHttpServletRequest invalidRequest = new MockHttpServletRequest();
        invalidRequest.addHeader("Authorization", "Bearer invalid-token");
        when(jwtService.extractUserId("invalid-token"))
                .thenThrow(new RuntimeException("Invalid token"));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountController.getAccountById(1L, invalidRequest));
        assertEquals("Invalid token", exception.getMessage());
    }

    @Test
    void getAuthenticatedUserId_MissingAuthorizationHeader() {
        // Given
        MockHttpServletRequest noAuthRequest = new MockHttpServletRequest();
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountController.getAccountById(1L, noAuthRequest));
        assertEquals("No valid authentication token found", exception.getMessage());
    }
}