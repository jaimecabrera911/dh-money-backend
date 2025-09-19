package com.dhmoney.service;

import com.dhmoney.dto.TransferenceRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.entity.Account;
import com.dhmoney.entity.Transaction;
import com.dhmoney.repository.AccountRepository;
import com.dhmoney.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransferenceService {
    
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    
    @Transactional
    public TransactionResponse createTransference(Long accountId, TransferenceRequest request) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(accountId);
        transaction.setAmount(request.getAmount());
        transaction.setDated(LocalDateTime.now());
        transaction.setDescription("Transfer");
        transaction.setDestination(request.getDestination());
        transaction.setOrigin(request.getOrigin());
        transaction.setType("TRANSFER");
        
        transaction = transactionRepository.save(transaction);
        
        // Update account balance (subtract for outgoing transfer)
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
    
    public List<TransactionResponse> getTransferencesByAccountId(Long accountId) {
        List<Transaction> transfers = transactionRepository.findByAccountIdAndType(accountId, "TRANSFER");
        return transfers.stream()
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