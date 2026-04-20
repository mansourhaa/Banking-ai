package org.example.banking.service;

import lombok.RequiredArgsConstructor;
import org.example.banking.model.AuditLog;
import org.example.banking.dao.repository.AuditLogRepository;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public void log(Long userId, String userEmail, String action, String details) {
        log(userId, userEmail, action, details, null, "SUCCESS");
    }

    public void log(Long userId, String userEmail, String action,
                    String details, String ipAddress, String status) {
        AuditLog entry = AuditLog.builder()
                .userId(userId)
                .userEmail(userEmail)
                .action(action)
                .details(details)
                .ipAddress(ipAddress)
                .status(status)
                .build();
        auditLogRepository.save(entry);
    }
}