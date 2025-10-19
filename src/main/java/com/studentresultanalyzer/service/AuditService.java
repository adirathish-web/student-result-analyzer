package com.studentresultanalyzer.service;

import com.studentresultanalyzer.model.AuditLog;
import com.studentresultanalyzer.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {
    private final AuditLogRepository auditLogRepository;

    public void record(String action, String performedBy, String description) {
        AuditLog log = AuditLog.builder()
                .action(action)
                .performedBy(performedBy)
                .timestamp(Instant.now())
                .description(description)
                .build();
        auditLogRepository.save(log);
    }

    public List<AuditLog> recent(int limit) {
        return auditLogRepository.findAllByOrderByTimestampDesc(PageRequest.of(0, limit));
    }
}
