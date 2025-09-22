package com.dhmoney.service;

import com.dhmoney.dto.DepositRequest;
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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DepositServiceTest {

    @Mock
    private TransactionRepository transactionRepository;
    
    @Mock
    private AccountRepository accountRepository;
    
    @InjectMocks
    private DepositService depositService;
    
    private DepositRequest depositRequest;
    private Transaction transaction;
    private Account account;

    @BeforeEach
    void setUp() {
        depositRequest = new DepositRequest();
        depositRequest.setAmount(new BigDecimal("500.00"));
        depositRequest.setDestination("account.destination");
        depositRequest.setOrigin("ATM");
        depositRequest.setDated("2024-01-01");
        
        transaction = new Transaction();
        transaction.setId(1L);
        transaction.setAccountId(1L);
        transaction.setAmount(new BigDecimal("500.00"));
        transaction.setDated(LocalDateTime.now());
        transaction.setDescription("Deposit");
        transaction.setDestination("account.destination");
        transaction.setOrigin("ATM");
        transaction.setType("DEPOSIT");
        
        account = new Account();
        account.setId(1L);
        account.setAvailableAmount(new BigDecimal("1000.00"));
    }

    @Test
    void createDeposit_Success() {
        // Given
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        
        // When
        TransactionResponse response = depositService.createDeposit(1L, depositRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(1L, response.getAccountId());
        assertEquals(new BigDecimal("500.00"), response.getAmount());
        assertEquals("Deposit", response.getDescription());
        assertEquals("account.destination", response.getDestination());
        assertEquals("ATM", response.getOrigin());
        assertEquals("DEPOSIT", response.getType());
        
        verify(transactionRepository).save(any(Transaction.class));
        verify(accountRepository).findById(1L);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void createDeposit_AccountNotFound() {
        // Given
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(accountRepository.findById(1L)).thenReturn(Optional.empty());
        
        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class, 
            () -> depositService.createDeposit(1L, depositRequest));
        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void createDeposit_UpdatesAccountBalance() {
        // Given
        BigDecimal initialBalance = new BigDecimal("1000.00");
        BigDecimal depositAmount = new BigDecimal("500.00");
        BigDecimal expectedBalance = new BigDecimal("1500.00");
        
        account.setAvailableAmount(initialBalance);
        depositRequest.setAmount(depositAmount);
        
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        
        // When
        depositService.createDeposit(1L, depositRequest);
        
        // Then
        verify(accountRepository).save(argThat(acc -> 
            acc.getAvailableAmount().equals(expectedBalance)));
    }

    @Test
    void createDeposit_CreatesCorrectTransaction() {
        // Given
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        
        // When
        depositService.createDeposit(1L, depositRequest);
        
        // Then
        verify(transactionRepository).save(argThat(t -> 
            t.getAccountId().equals(1L) &&
            t.getAmount().equals(new BigDecimal("500.00")) &&
            t.getDescription().equals("Deposit") &&
            t.getDestination().equals("account.destination") &&
            t.getOrigin().equals("ATM") &&
            t.getType().equals("DEPOSIT")
        ));
    }

    @Test
    void createDeposit_WithZeroAmount() {
        // Given
        depositRequest.setAmount(BigDecimal.ZERO);
        transaction.setAmount(BigDecimal.ZERO);
        
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        
        // When
        TransactionResponse response = depositService.createDeposit(1L, depositRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(BigDecimal.ZERO, response.getAmount());
        
        // Account balance should remain the same
        verify(accountRepository).save(argThat(acc -> 
            acc.getAvailableAmount().equals(new BigDecimal("1000.00"))));
    }

    @Test
    void createDeposit_WithNegativeAmount() {
        // Given
        BigDecimal negativeAmount = new BigDecimal("-100.00");
        depositRequest.setAmount(negativeAmount);
        transaction.setAmount(negativeAmount);
        
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);
        when(accountRepository.findById(1L)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        
        // When
        TransactionResponse response = depositService.createDeposit(1L, depositRequest);
        
        // Then
        assertNotNull(response);
        assertEquals(negativeAmount, response.getAmount());
        
        // Account balance should decrease
        verify(accountRepository).save(argThat(acc -> 
            acc.getAvailableAmount().equals(new BigDecimal("900.00"))));
    }
}