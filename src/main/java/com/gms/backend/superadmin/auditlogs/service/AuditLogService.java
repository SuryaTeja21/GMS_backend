package com.gms.backend.superadmin.auditlogs.service;

import java.util.List;
import java.util.Map;
import com.gms.backend.superadmin.auditlogs.dto.AuditLogRequestDto;

/**
 * AuditLogService contract.
 */
public interface AuditLogService {

    /**
     * GET /api/super-admin/audit-logs
     * All parameters are optional; null / "all" = no filter applied.
     */
    List<Map<String, Object>> getAuditLogs(String action, String entity,
                                           String dateFilter, String search);

    void createAuditLog(AuditLogRequestDto request);
}
