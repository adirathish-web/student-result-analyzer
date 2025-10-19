package com.studentresultanalyzer.controller;

import com.studentresultanalyzer.model.AuditLog;
import com.studentresultanalyzer.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@CrossOrigin
@RequiredArgsConstructor
public class AuditController {
    private final AuditService auditService;

    @GetMapping("/logs")
    public List<AuditLog> recent(@RequestParam(defaultValue = "10") int limit) {
        return auditService.recent(limit);
    }
}
