package org.example.banking.dao.repository;

import org.example.banking.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AuditLogRepository
        extends JpaRepository<AuditLog, Long> {

    // ✅ par userId (Long)
    List<AuditLog> findByUserIdOrderByTimestampDesc(Long userId);

    // ✅ par email
    List<AuditLog> findByUserEmailOrderByTimestampDesc(String email);

    // ✅ pagination
    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);
}