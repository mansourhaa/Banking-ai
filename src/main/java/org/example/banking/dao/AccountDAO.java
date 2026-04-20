package org.example.banking.dao;

import org.example.banking.model.Account;
import java.util.List;
import java.util.Optional;

public interface AccountDAO {
    List<Account>     findByUserId(Long userId);
    Optional<Account> findById(Long id);
    Account           save(Account account);
    List<Account>     saveAll(List<Account> accounts);
}