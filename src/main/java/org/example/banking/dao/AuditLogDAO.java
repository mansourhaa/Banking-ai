package org.example.banking.dao;

import org.example.banking.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface AuditLogDAO {
    AuditLog       save(AuditLog log);
    List<AuditLog> findByUserIdOrderByTimestampDesc(Long userId);
    Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable);
}