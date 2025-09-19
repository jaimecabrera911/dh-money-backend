package com.dhmoney.service;

import com.dhmoney.dto.TransactionRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.entity.Account;
import com.dhmoney.entity.Transaction;
import com.dhmoney.repository.AccountRepository;
import com.dhmoney.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    
    @Transactional
    public TransactionResponse createTransaction(Long accountId, TransactionRequest request) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(accountId);
        transaction.setAmount(request.getAmount());
        transaction.setDated(LocalDateTime.now());
        transaction.setDescription(request.getDescription());
        transaction.setDestination("string");
        transaction.setOrigin("string");
        transaction.setType("string");
        
        transaction = transactionRepository.save(transaction);
        
        // Update account balance (subtract for outgoing transaction)
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.setAvailableAmount(account.getAvailableAmount().subtract(request.getAmount()));
        accountRepository.save(account);
        
        return new TransactionResponse(
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getDated().toString(),
                transaction.getDescription(),
                transaction.getDestination(),
                transaction.getId(),
                transaction.getOrigin(),
                transaction.getType()
        );
    }
    
    public TransactionResponse getTransaction(Long accountId, Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found"));
        
        return new TransactionResponse(
                transaction.getAccountId(),
                transaction.getAmount(),
                transaction.getDated().toString(),
                transaction.getDescription(),
                transaction.getDestination(),
                transaction.getId(),
                transaction.getOrigin(),
                transaction.getType()
        );
    }
    
    public List<TransactionResponse> getLastTransactions(Long accountId, int limit) {
        List<Transaction> transactions = transactionRepository
                .findByAccountIdOrderByDatedDesc(accountId, PageRequest.of(0, limit));
        
        return transactions.stream()
                .map(transaction -> new TransactionResponse(
                        transaction.getAccountId(),
                        transaction.getAmount(),
                        transaction.getDated().toString(),
                        transaction.getDescription(),
                        transaction.getDestination(),
                        transaction.getId(),
                        transaction.getOrigin(),
                        transaction.getType()
                ))
                .collect(Collectors.toList());
    }
    
    public List<TransactionResponse> getAllTransactionsByAccountId(Long accountId) {
        List<Transaction> transactions = transactionRepository.findByAccountIdOrderByDatedDesc(accountId);
        
        return transactions.stream()
                .map(transaction -> new TransactionResponse(
                        transaction.getAccountId(),
                        transaction.getAmount(),
                        transaction.getDated().toString(),
                        transaction.getDescription(),
                        transaction.getDestination(),
                        transaction.getId(),
                        transaction.getOrigin(),
                        transaction.getType()
                ))
                .collect(Collectors.toList());
    }
}