package com.gms.backend.superadmin.auditlogs.controller;

import com.gms.backend.superadmin.auditlogs.service.AuditLogServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.gms.backend.superadmin.auditlogs.dto.AuditLogRequestDto;
import java.util.Map;

/**
 * AuditLogController – thin REST controller; all logic is in AuditLogService.
 *
 * Endpoints (matching frontend auditLogs.js + useAuditLogs.js):
 *   GET /api/super-admin/audit-logs
 *       ?action=LOGIN&entity=AUTH&dateFilter=7d&search=admin
 */
@RestController("superadminAuditlogsAuditLogController")
@RequestMapping("/api/super-admin")
@RequiredArgsConstructor

public class AuditLogController {

    private final AuditLogServiceImpl auditLogService;

    // ── GET AUDIT LOGS ───────────────────────────────────────────────────
    @GetMapping("/audit-logs")
    public ResponseEntity<?> getAuditLogs(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entity,
            @RequestParam(required = false) String dateFilter,
            @RequestParam(required = false) String search) {
        try {
            return ResponseEntity.ok(auditLogService.getAuditLogs(action, entity, dateFilter, search));
        } catch (Exception e) {
            // Graceful fallback: return mock data if the table doesn't exist yet
            return ResponseEntity.ok(auditLogService.getMockAuditLogs());
        }
    }

    // ── CREATE AUDIT LOG ─────────────────────────────────────────────────
    @PostMapping("/audit-logs")
    public ResponseEntity<?> createAuditLog(@RequestBody AuditLogRequestDto request) {
        try {
            auditLogService.createAuditLog(request);
            return ResponseEntity.ok(Map.of("message", "Audit log created successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Failed to create audit log", "error", e.getMessage()));
        }
    }
}
