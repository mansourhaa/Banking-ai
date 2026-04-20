package org.example.banking.dao.impl;

import lombok.RequiredArgsConstructor;
import org.example.banking.dao.AccountDAO;
import org.example.banking.model.Account;
import org.example.banking.dao.repository.AccountRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class AccountDaoImpl implements AccountDAO {

    private final AccountRepository accountRepository;

    @Override
    public List<Account> findByUserId(Long userId) {
        return accountRepository.findByUserId(userId);
    }

    @Override
    public Optional<Account> findById(Long id) {
        return accountRepository.findById(id);
    }

    @Override
    public Account save(Account account) {
        return accountRepository.save(account);
    }

    @Override
    public List<Account> saveAll(List<Account> accounts) {
        return accountRepository.saveAll(accounts);
    }
}