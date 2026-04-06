package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.banking.dto.response.AccountResponse;
import org.example.banking.model.Account;
import org.example.banking.repository.AccountRepository;
import org.example.banking.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    // ── Get current logged-in user id ──────────────────────────────────────
    private Long getCurrentUserId() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }

    // ── Get all accounts for current user ──────────────────────────────────
    public List<AccountResponse> getMyAccounts() {
        Long userId = getCurrentUserId();
        return accountRepository.findByUserId(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get one account by id ──────────────────────────────────────────────
    public AccountResponse getAccountById(Long accountId) {
        Long userId = getCurrentUserId();
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (!account.getUserId().equals(userId))
            throw new RuntimeException("Access denied");

        return toResponse(account);
    }

    // ── Map model to response DTO ──────────────────────────────────────────
    private AccountResponse toResponse(Account account) {
        return AccountResponse.builder()
                .id(account.getId())
                .accountNumber(account.getNumeroCompte())  // was getAccountNumber()
                .type(account.getType())
                .solde(account.getSolde())
                .devise(account.getDevise())
                .createdAt(account.getCreatedAt())
                .build();
    }
}