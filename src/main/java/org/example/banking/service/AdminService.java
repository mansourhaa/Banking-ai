package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.banking.dto.response.AccountResponse;
import org.example.banking.dto.response.AdminUserResponse;
import org.example.banking.dto.response.TransactionResponse;
import org.example.banking.model.Account;
import org.example.banking.model.AuditLog;
import org.example.banking.model.Transaction;
import org.example.banking.model.User;
import org.example.banking.dao.repository.AccountRepository;
import org.example.banking.dao.repository.AuditLogRepository;
import org.example.banking.dao.repository.RefreshTokenRepository;
import org.example.banking.dao.repository.TransactionRepository;
import org.example.banking.dao.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository         userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuditLogRepository     auditLogRepository;
    private final AuditLogService        auditLogService;
    private final AccountRepository      accountRepository;
    private final TransactionRepository  transactionRepository;

    private String currentEmail() {
        return SecurityContextHolder.getContext()
                .getAuthentication().getName();
    }

    private User currentUser() {
        return userRepository.findByEmail(currentEmail())
                .orElseThrow(() ->
                        new RuntimeException("Admin not found"));
    }

    public List<AdminUserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toAdminResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public String kickUser(Long targetUserId) {
        User admin  = currentUser();
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (target.getId().equals(admin.getId()))
            throw new RuntimeException("Cannot kick yourself");

        refreshTokenRepository.deleteByEmail(target.getEmail()); // ✅

        auditLogService.log(
                admin.getId(), admin.getEmail(),
                "KICK_USER", "Kicked: " + target.getEmail(),
                null, "SUCCESS");

        return "User " + target.getEmail() + " kicked";
    }

    @Transactional
    public String banUser(Long targetUserId) {
        User admin  = currentUser();
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (target.getId().equals(admin.getId()))
            throw new RuntimeException("Cannot ban yourself");

        target.setRole("BANNED");
        userRepository.save(target);

        refreshTokenRepository.deleteByEmail(target.getEmail()); // ✅

        auditLogService.log(
                admin.getId(), admin.getEmail(),
                "BAN_USER", "Banned: " + target.getEmail(),
                null, "SUCCESS");

        return "User " + target.getEmail() + " banned";
    }

    @Transactional
    public String unbanUser(Long targetUserId) {
        User admin  = currentUser();
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        target.setRole("CLIENT");
        userRepository.save(target);

        auditLogService.log(
                admin.getId(), admin.getEmail(),
                "UNBAN_USER", "Unbanned: " + target.getEmail(),
                null, "SUCCESS");

        return "User " + target.getEmail() + " unbanned";
    }

    @Transactional
    public String promoteUser(Long targetUserId) {
        User admin  = currentUser();
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        target.setRole("ADMIN");
        userRepository.save(target);

        auditLogService.log(
                admin.getId(), admin.getEmail(),
                "PROMOTE_USER", "Promoted: " + target.getEmail(),
                null, "SUCCESS");

        return target.getEmail() + " is now ADMIN";
    }

    @Transactional
    public String demoteUser(Long targetUserId) {
        User admin  = currentUser();
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        if (target.getId().equals(admin.getId()))
            throw new RuntimeException("Cannot demote yourself");

        target.setRole("CLIENT");
        userRepository.save(target);

        auditLogService.log(
                admin.getId(), admin.getEmail(),
                "DEMOTE_USER", "Demoted: " + target.getEmail(),
                null, "SUCCESS");

        return target.getEmail() + " demoted to CLIENT";
    }

    public Page<AuditLog> getAuditLogs(int page, int size) {
        return auditLogRepository
                .findAllByOrderByTimestampDesc(
                        PageRequest.of(page, size));
    }

    public List<AuditLog> getUserAuditLogs(Long userId) {
        return auditLogRepository
                .findByUserIdOrderByTimestampDesc(userId);
    }

    public List<TransactionResponse> getUserTransactions(
            Long userId) {
        return transactionRepository
                .findByUserIdOrderByDateDesc(userId).stream()
                .map(this::toTxResponse)
                .collect(Collectors.toList());
    }

    public List<AccountResponse> getUserAccounts(Long userId) {
        return accountRepository.findByUserId(userId).stream()
                .map(this::toAccResponse)
                .collect(Collectors.toList());
    }

    public Map<String, Object> exportUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        List<Account>     accounts =
                accountRepository.findByUserId(userId);
        List<Transaction> transactions =
                transactionRepository.findByUserIdOrderByDateDesc(userId);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("user", toAdminResponse(user));
        data.put("accounts", accounts.stream()
                .map(this::toAccResponse).collect(Collectors.toList()));
        data.put("transactions", transactions.stream()
                .map(this::toTxResponse).collect(Collectors.toList()));
        data.put("totalBalance", accounts.stream()
                .map(Account::getSolde).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        data.put("totalCredit", transactions.stream()
                .filter(t -> "CREDIT".equals(t.getType()))
                .map(Transaction::getMontant).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        data.put("totalDebit", transactions.stream()
                .filter(t -> "DEBIT".equals(t.getType()))
                .map(Transaction::getMontant).filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add));

        User admin = currentUser();
        auditLogService.log(
                admin.getId(), admin.getEmail(),
                "EXPORT_USER", "Exported: " + user.getEmail(),
                null, "SUCCESS");

        return data;
    }

    public List<Map<String, Object>> exportAll() {
        User admin = currentUser();

        List<Map<String, Object>> result = userRepository.findAll()
                .stream().map(u -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("user", toAdminResponse(u));
                    List<Account> accounts =
                            accountRepository.findByUserId(u.getId());
                    entry.put("accounts", accounts.stream()
                            .map(this::toAccResponse)
                            .collect(Collectors.toList()));
                    entry.put("totalBalance", accounts.stream()
                            .map(Account::getSolde).filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add));
                    entry.put("transactionCount", transactionRepository
                            .findByUserIdOrderByDateDesc(u.getId()).size());
                    return entry;
                }).collect(Collectors.toList());

        auditLogService.log(
                admin.getId(), admin.getEmail(),
                "EXPORT_ALL",
                "Exported all users (" + result.size() + ")",
                null, "SUCCESS");

        return result;
    }

    // ── MAPPERS ───────────────────────────────────────────────
    private AdminUserResponse toAdminResponse(User u) {
        return AdminUserResponse.builder()
                .id(u.getId()).nom(u.getNom())
                .email(u.getEmail()).role(u.getRole())
                .langue(u.getLangue()).ville(u.getVille())
                .createdAt(u.getCreatedAt()).build();
    }

    private TransactionResponse toTxResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId()).accountId(t.getAccountId())
                .montant(t.getMontant()).type(t.getType())
                .categorie(t.getCategorie())
                .description(t.getDescription())
                .date(t.getDate()).build();
    }

    private AccountResponse toAccResponse(Account a) {
        return AccountResponse.builder()
                .id(a.getId())
                .accountNumber(a.getAccountNumber()) // ✅
                .type(a.getType()).solde(a.getSolde())
                .devise(a.getDevise())
                .createdAt(a.getCreatedAt()).build();
    }
}