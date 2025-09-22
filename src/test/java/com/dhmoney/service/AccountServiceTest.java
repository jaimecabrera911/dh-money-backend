package com.dhmoney.service;

import com.dhmoney.dto.AccountResponse;
import com.dhmoney.entity.Account;
import com.dhmoney.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;
    
    @InjectMocks
    private AccountService accountService;
    
    private Account account1;
    private Account account2;

    @BeforeEach
    void setUp() {
        account1 = new Account();
        account1.setId(1L);
        account1.setAlias("juan.perez");
        account1.setAvailableAmount(new BigDecimal("1000.00"));
        account1.setCvu("1234567890123456789012");
        account1.setUserId(1L);
        
        account2 = new Account();
        account2.setId(2L);
        account2.setAlias("maria.garcia");
        account2.setAvailableAmount(new BigDecimal("500.00"));
        account2.setCvu("2234567890123456789012");
        account2.setUserId(2L);
    }

    @Test
    void getAccountsByUserId_Success() {
        // Given
        Long userId = 1L;
        when(accountRepository.findByUserId(userId)).thenReturn(Arrays.asList(account1));
        
        // When
        List<AccountResponse> responses = accountService.getAccountsByUserId(userId, userId);
        
        // Then
        assertEquals(1, responses.size());
        AccountResponse response = responses.get(0);
        assertEquals(1L, response.getId());
        assertEquals("juan.perez", response.getAlias());
        assertEquals(new BigDecimal("1000.00"), response.getAvailableAmount());
        assertEquals("1234567890123456789012", response.getCvu());
        assertEquals(1L, response.getUserId());
    }

    @Test
    void getAccountsByUserId_AccessDenied() {
        // Given
        Long userId = 1L;
        Long authenticatedUserId = 2L;
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountService.getAccountsByUserId(userId, authenticatedUserId));
        assertEquals("Access denied: You can only view your own accounts", exception.getMessage());
    }

    @Test
    void getAccountById_Success() {
        // Given
        Long accountId = 1L;
        Long authenticatedUserId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account1));
        
        // When
        AccountResponse response = accountService.getAccountById(accountId, authenticatedUserId);
        
        // Then
        assertEquals(1L, response.getId());
        assertEquals("juan.perez", response.getAlias());
        assertEquals(new BigDecimal("1000.00"), response.getAvailableAmount());
        assertEquals("1234567890123456789012", response.getCvu());
        assertEquals(1L, response.getUserId());
    }

    @Test
    void getAccountById_AccountNotFound() {
        // Given
        Long accountId = 999L;
        Long authenticatedUserId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountService.getAccountById(accountId, authenticatedUserId));
        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void getAccountById_AccessDenied() {
        // Given
        Long accountId = 1L;
        Long authenticatedUserId = 2L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account1));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountService.getAccountById(accountId, authenticatedUserId));
        assertEquals("Access denied: You can only view your own accounts", exception.getMessage());
    }

    @Test
    void validateAccountOwnership_Success() {
        // Given
        Long accountId = 1L;
        Long authenticatedUserId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account1));
        
        // When & Then
        assertDoesNotThrow(() -> accountService.validateAccountOwnership(accountId, authenticatedUserId));
    }

    @Test
    void validateAccountOwnership_AccountNotFound() {
        // Given
        Long accountId = 999L;
        Long authenticatedUserId = 1L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountService.validateAccountOwnership(accountId, authenticatedUserId));
        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void validateAccountOwnership_AccessDenied() {
        // Given
        Long accountId = 1L;
        Long authenticatedUserId = 2L;
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account1));
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> accountService.validateAccountOwnership(accountId, authenticatedUserId));
        assertEquals("Access denied: You can only access your own accounts", exception.getMessage());
    }
}