package org.example.banking.dao.impl;

import lombok.RequiredArgsConstructor;
import org.example.banking.dao.AuditLogDAO;
import org.example.banking.model.AuditLog;
import org.example.banking.dao.repository.AuditLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class AuditLogDaoImpl implements AuditLogDAO {

    private final AuditLogRepository auditLogRepository;

    @Override
    public AuditLog save(AuditLog log) {
        return auditLogRepository.save(log);
    }

    @Override
    public List<AuditLog> findByUserIdOrderByTimestampDesc(Long userId) {
        return auditLogRepository
                .findByUserIdOrderByTimestampDesc(userId);
    }

    @Override
    public Page<AuditLog> findAllByOrderByTimestampDesc(Pageable pageable) {
        return auditLogRepository
                .findAllByOrderByTimestampDesc(pageable);
    }
}