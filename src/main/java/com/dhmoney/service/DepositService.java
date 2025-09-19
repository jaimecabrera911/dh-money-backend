package com.dhmoney.service;

import com.dhmoney.dto.DepositRequest;
import com.dhmoney.dto.TransactionResponse;
import com.dhmoney.entity.Account;
import com.dhmoney.entity.Transaction;
import com.dhmoney.repository.AccountRepository;
import com.dhmoney.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DepositService {
    
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    
    @Transactional
    public TransactionResponse createDeposit(Long accountId, DepositRequest request) {
        Transaction transaction = new Transaction();
        transaction.setAccountId(accountId);
        transaction.setAmount(request.getAmount());
        transaction.setDated(LocalDateTime.now());
        transaction.setDescription("Deposit");
        transaction.setDestination(request.getDestination());
        transaction.setOrigin(request.getOrigin());
        transaction.setType("DEPOSIT");
        
        transaction = transactionRepository.save(transaction);
        
        // Update account balance
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        account.setAvailableAmount(account.getAvailableAmount().add(request.getAmount()));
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
}