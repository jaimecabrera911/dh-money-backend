package com.dhmoney.service;

import com.dhmoney.dto.AccountResponse;
import com.dhmoney.entity.Account;
import com.dhmoney.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {
    
    private final AccountRepository accountRepository;
    
    public List<AccountResponse> getAccountsByUserId(Long userId, Long authenticatedUserId) {
        if (!userId.equals(authenticatedUserId)) {
            throw new RuntimeException("Access denied: You can only view your own accounts");
        }
        return accountRepository.findByUserId(userId)
                .stream()
                .map(this::toAccountResponse)
                .collect(Collectors.toList());
    }
    
    public AccountResponse getAccountById(Long id, Long authenticatedUserId) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        
        if (!account.getUserId().equals(authenticatedUserId)) {
            throw new RuntimeException("Access denied: You can only view your own accounts");
        }
        
        return toAccountResponse(account);
    }
    
    public void validateAccountOwnership(Long accountId, Long authenticatedUserId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        
        if (!account.getUserId().equals(authenticatedUserId)) {
            throw new RuntimeException("Access denied: You can only access your own accounts");
        }
    }
    
    private AccountResponse toAccountResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAlias(),
                account.getAvailableAmount(),
                account.getCvu(),
                account.getUserId()
        );
    }
}