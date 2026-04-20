package org.example.banking.dao;

import org.example.banking.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface TransactionDAO {
    List<Transaction>  findByUserIdOrderByDateDesc(Long userId);
    List<Transaction>  findByAccountIdOrderByDateDesc(Long accountId);
    Transaction        save(Transaction transaction);

    Page<Transaction>  findByUserId(Long userId, Pageable pageable);
    Page<Transaction>  findByUserIdAndType(
            Long userId, String type, Pageable pageable);
    Page<Transaction>  findByUserIdAndCategorie(
            Long userId, String categorie, Pageable pageable);
    Page<Transaction>  findByUserIdAndTypeAndCategorie(
            Long userId, String type, String categorie, Pageable pageable);

    Double sumMontantByUserIdAndType(Long userId, String type);
    String findTopCategoryByUserId(Long userId);
}