package org.example.banking.dao.repository;

import org.example.banking.model.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // ✅ par userId
    List<Transaction> findByUserIdOrderByDateDesc(Long userId);
    List<Transaction> findByAccountIdOrderByDateDesc(Long accountId);

    // ✅ pagination par userId
    Page<Transaction> findByUserIdOrderByDateDesc(
            Long userId, Pageable pageable);
    Page<Transaction> findByUserIdAndTypeOrderByDateDesc(
            Long userId, String type, Pageable pageable);
    Page<Transaction> findByUserIdAndCategorieOrderByDateDesc(
            Long userId, String categorie, Pageable pageable);
    Page<Transaction> findByUserIdAndTypeAndCategorieOrderByDateDesc(
            Long userId, String type, String categorie, Pageable pageable);

    @Query("SELECT COALESCE(SUM(t.montant), 0) FROM Transaction t " +
            "WHERE t.userId = :userId AND t.type = :type")
    Double sumMontantByUserIdAndType(
            @Param("userId") Long userId,
            @Param("type") String type);

    @Query(value = "SELECT t.categorie FROM transactions t " +
            "WHERE t.user_id = :userId AND t.type = 'DEBIT' " +
            "GROUP BY t.categorie ORDER BY SUM(t.montant) DESC LIMIT 1",
            nativeQuery = true)
    String findTopCategoryByUserId(@Param("userId") Long userId);
}