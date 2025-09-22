package com.dhmoney.service;

import com.dhmoney.dto.TransactionRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.entity.Account;
import com.dhmoney.entity.Transaction;
import com.dhmoney.repository.AccountRepository;
import com.dhmoney.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;
    
    @Mock
    private AccountRepository accountRepository;
    
    @InjectMocks
    private TransactionService transactionService;
    
    private TransactionRequest transactionRequest;
    private Transaction transaction;
    private Account account;

    @BeforeEach
    void setUp() {
        transactionRequest = new TransactionRequest();
        transactionRequest.setAmount(new BigDecimal("100.00"));
        transactionRequest.setDescription("Test transaction");
        
        transaction = new Transaction();
        transaction.setId(1L);
        transaction.setAccountId(1L);
        transaction.setAmount(new BigDecimal("100.00"));
        transaction.setDated(LocalDateTime.now());
        transaction.setDescription("Test transaction");
        transaction.setDestination("string");
        transaction.setOrigin("string");
        transaction.setType("string");
        
        account = new Account();
        account.setId(1L);
        account.setAvailableAmount(new BigDecimal("1000.00"));
    }

    @Test
    void createTransaction_Success() {
        // Given
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        
        // When
        TransactionResponse response = transactionService.createTransaction(1L, transactionRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getAccountId());
        assertEquals(new BigDecimal("100.00"), response.getAmount());
        assertEquals("Test transaction", response.getDescription());
        
        verify(transactionRepository).save(any(Transaction.class));
        verify(accountRepository).findById(1L);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void createTransaction_AccountNotFound() {
        // Given
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> transactionService.createTransaction(1L, transactionRequest));
        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void getTransaction_Success() {
        // Given
        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));
        
        // When
        TransactionResponse response = transactionService.getTransaction(1L, 1L);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getAccountId());
        assertEquals(new BigDecimal("100.00"), response.getAmount());
        assertEquals("Test transaction", response.getDescription());
    }

    @Test
    void getTransaction_TransactionNotFound() {
        // Given
        when(transactionRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> transactionService.getTransaction(1L, 1L));
        assertEquals("Transaction not found", exception.getMessage());
    }

    @Test
    void getLastTransactions_Success() {
        // Given
        List<Transaction> transactions = Arrays.asList(transaction);
        when(transactionRepository.findByAccountIdOrderByDatedDesc(eq(1L), any(PageRequest.class)))
            .thenReturn(transactions);
        
        // When
        List<TransactionResponse> responses = transactionService.getLastTransactions(1L, 5);
        
        // Then
        assertEquals(1, responses.size());
        TransactionResponse response = responses.get(0);
        assertEquals(1L, response.getAccountId());
        assertEquals(new BigDecimal("100.00"), response.getAmount());
        assertEquals("Test transaction", response.getDescription());
    }

    @Test
    void getAllTransactionsByAccountId_Success() {
        // Given
        List<Transaction> transactions = Arrays.asList(transaction);
        when(transactionRepository.findByAccountIdOrderByDatedDesc(1L)).thenReturn(transactions);
        
        // When
        List<TransactionResponse> responses = transactionService.getAllTransactionsByAccountId(1L);
        
        // Then
        assertEquals(1, responses.size());
        TransactionResponse response = responses.get(0);
        assertEquals(1L, response.getAccountId());
        assertEquals(new BigDecimal("100.00"), response.getAmount());
        assertEquals("Test transaction", response.getDescription());
    }

    @Test
    void getAllTransactionsByAccountId_EmptyList() {
        // Given
        when(transactionRepository.findByAccountIdOrderByDatedDesc(1L)).thenReturn(Arrays.asList());
        
        // When
        List<TransactionResponse> responses = transactionService.getAllTransactionsByAccountId(1L);
        
        // Then
        assertTrue(responses.isEmpty());
    }
}