package com.gms.backend.superadmin.auditlogs.dto;

import lombok.Data;

/**
 * Query parameters for GET /api/super-admin/audit-logs.
 * Matches what the React frontend passes via useAuditLogs hook.
 *
 * All fields are optional.
 *   action     – e.g. "LOGIN", "CREATE", "UPDATE", "DELETE", "all"
 *   entity     – e.g. "Organization", "Branch", "User", "all"
 *   dateFilter – "24h" | "7d" | "30d" | "all"
 *   search     – free-text search (performed_by, resource_type, action, ip_address)
 */
@Data
public class AuditLogFilterDto {
    private String action;
    private String entity;
    private String dateFilter;
    private String search;
}
