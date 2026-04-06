package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.banking.dto.request.TransactionRequest;
import org.example.banking.dto.request.TransferRequest;
import org.example.banking.dto.response.TransactionResponse;
import org.example.banking.model.Account;
import org.example.banking.model.Transaction;
import org.example.banking.repository.AccountRepository;
import org.example.banking.repository.TransactionRepository;
import org.example.banking.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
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

    // ── Get all transactions for current user ──────────────────────────────
    public List<TransactionResponse> getMyTransactions() {
        Long userId = getCurrentUserId();
        return transactionRepository.findByUserIdOrderByDateDesc(userId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Get transactions by account ────────────────────────────────────────
    public List<TransactionResponse> getByAccount(Long accountId) {
        return transactionRepository
                .findByAccountIdOrderByDateDesc(accountId)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ── Add new transaction ────────────────────────────────────────────────
    @Transactional
    public TransactionResponse addTransaction(TransactionRequest request) {
        Long userId = getCurrentUserId();

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (!account.getUserId().equals(userId))
            throw new RuntimeException("Access denied");

        // Update account balance
        if ("CREDIT".equals(request.getType())) {
            account.setSolde(account.getSolde().add(request.getMontant()));
        } else {
            if (account.getSolde().compareTo(request.getMontant()) < 0)
                throw new RuntimeException("Insufficient balance");
            account.setSolde(account.getSolde().subtract(request.getMontant()));
        }
        accountRepository.save(account);

        // Save transaction
        Transaction transaction = Transaction.builder()
                .userId(userId)
                .accountId(request.getAccountId())
                .montant(request.getMontant())
                .type(request.getType())
                .categorie(request.getCategorie())
                .description(request.getDescription())
                .build();

        return toResponse(transactionRepository.save(transaction));
    }

    // ── Transfer between accounts ──────────────────────────────────────────
    @Transactional
    public TransactionResponse transfer(TransferRequest request) {
        Long userId = getCurrentUserId();

        Account fromAccount = accountRepository.findById(request.getFromAccountId())
                .orElseThrow(() -> new RuntimeException("Source account not found"));

        Account toAccount = accountRepository.findById(request.getToAccountId())
                .orElseThrow(() -> new RuntimeException("Destination account not found"));

        if (!fromAccount.getUserId().equals(userId))
            throw new RuntimeException("Access denied");

        if (fromAccount.getSolde().compareTo(request.getMontant()) < 0)
            throw new RuntimeException("Solde insuffisant");

        // Debit source
        fromAccount.setSolde(fromAccount.getSolde().subtract(request.getMontant()));
        accountRepository.save(fromAccount);

        // Credit destination
        toAccount.setSolde(toAccount.getSolde().add(request.getMontant()));
        accountRepository.save(toAccount);

        // Save VIREMENT transaction
        Transaction debit = Transaction.builder()
                .userId(userId)
                .accountId(request.getFromAccountId())
                .montant(request.getMontant())
                .type("VIREMENT")
                .categorie("VIREMENT")
                .description(request.getDescription() != null
                        ? request.getDescription()
                        : "Virement vers compte " + toAccount.getNumeroCompte())
                .build();

        return toResponse(transactionRepository.save(debit));
    }

    // ── Map to response ────────────────────────────────────────────────────
    private TransactionResponse toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .accountId(t.getAccountId())
                .montant(t.getMontant())
                .type(t.getType())
                .categorie(t.getCategorie())
                .description(t.getDescription())
                .date(t.getDate())
                .build();
    }
}