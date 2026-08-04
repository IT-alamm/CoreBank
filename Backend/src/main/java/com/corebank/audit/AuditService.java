package com.corebank.audit;

import com.corebank.entity.AuditLog;
import com.corebank.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void logAction(Long userId, String action, String ipAddress) {
        AuditLog log = AuditLog.builder()
                .userId(userId)
                .action(action)
                .ipAddress(ipAddress != null ? ipAddress : "0.0.0.0")
                .build();
        auditLogRepository.save(log);
    }
}
