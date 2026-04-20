package org.example.banking.dao.impl;

import lombok.RequiredArgsConstructor;
import org.example.banking.dao.TransactionDAO;
import org.example.banking.model.Transaction;
import org.example.banking.dao.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TransactionDaoImpl implements TransactionDAO {

    private final TransactionRepository transactionRepository;

    @Override
    public List<Transaction> findByUserIdOrderByDateDesc(Long userId) {
        return transactionRepository.findByUserIdOrderByDateDesc(userId);
    }

    @Override
    public List<Transaction> findByAccountIdOrderByDateDesc(Long accountId) {
        return transactionRepository.findByAccountIdOrderByDateDesc(accountId);
    }

    @Override
    public Transaction save(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    @Override
    public Page<Transaction> findByUserId(Long userId, Pageable pageable) {
        return transactionRepository
                .findByUserIdOrderByDateDesc(userId, pageable);
    }

    @Override
    public Page<Transaction> findByUserIdAndType(
            Long userId, String type, Pageable pageable) {
        return transactionRepository
                .findByUserIdAndTypeOrderByDateDesc(userId, type, pageable);
    }

    @Override
    public Page<Transaction> findByUserIdAndCategorie(
            Long userId, String categorie, Pageable pageable) {
        return transactionRepository
                .findByUserIdAndCategorieOrderByDateDesc(
                        userId, categorie, pageable);
    }

    @Override
    public Page<Transaction> findByUserIdAndTypeAndCategorie(
            Long userId, String type,
            String categorie, Pageable pageable) {
        return transactionRepository
                .findByUserIdAndTypeAndCategorieOrderByDateDesc(
                        userId, type, categorie, pageable);
    }

    @Override
    public Double sumMontantByUserIdAndType(Long userId, String type) {
        return transactionRepository
                .sumMontantByUserIdAndType(userId, type);
    }

    @Override
    public String findTopCategoryByUserId(Long userId) {
        return transactionRepository.findTopCategoryByUserId(userId);
    }
}