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
    
    public List<AccountResponse> getAccountsByUserId(Long userId) {
        return accountRepository.findByUserId(userId)
                .stream()
                .map(this::toAccountResponse)
                .collect(Collectors.toList());
    }
    
    public AccountResponse getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        return toAccountResponse(account);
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