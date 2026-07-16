package com.gms.backend.superadmin.auditlogs.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.gms.backend.superadmin.auditlogs.dto.AuditLogRequestDto;

import java.util.*;
import jakarta.annotation.PostConstruct;

/**
 * AuditLogJdbcRepository
 *
 * Holds all JdbcTemplate SQL operations for the audit_logs table.
 * Renamed from AuditLogRepository to avoid name conflict with the JPA
 * AuditLogRepository in the organizations package.
 *
 * DB columns handled:
 *   id, employee_id, employee_id, user_id, action, action_type, resource_type, entity_type,
 *   entity_name, resource_id, entity_id, performed_by, timestamp, performed_at, created_at,
 *   ip_address, result, description, changes, old_value, old_values, new_value, new_values,
 *   device_info
 */
@Repository("superadminAuditlogsAuditLogJdbcRepository")
@RequiredArgsConstructor
public class AuditLogJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    @PostConstruct
    public void seedDummyData() {
        try {
            Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM audit_logs", Integer.class);
            if (count != null && count == 0) {
                System.out.println("Seeding dummy audit logs...");
                jdbcTemplate.execute("INSERT INTO audit_logs (action, action_type, resource_type, entity_name, performed_by, result, description, ip_address, device_info, timestamp, created_at) VALUES " +
                    "('LOGIN', 'LOGIN', 'AUTH', 'AUTH', 'superadmin@manthatech.com', 'Success', 'User login successful', '192.168.1.101', 'Chrome 120.0 / Windows 11', NOW() - INTERVAL 2 HOUR, NOW() - INTERVAL 2 HOUR), " +
                    "('LOGOUT', 'LOGOUT', 'AUTH', 'AUTH', 'superadmin@manthatech.com', 'Success', 'Logged out successfully', '192.168.1.101', 'Chrome 120.0 / Windows 11', NOW() - INTERVAL 1 HOUR, NOW() - INTERVAL 1 HOUR), " +
                    "('LOGIN', 'LOGIN', 'AUTH', 'AUTH', 'mechanic@manthatech.com', 'Failed', 'User login attempt: Failed - Invalid Password', '10.0.0.55', 'Safari 16.0 / macOS', NOW() - INTERVAL 30 MINUTE, NOW() - INTERVAL 30 MINUTE), " +
                    "('LOGIN', 'LOGIN', 'AUTH', 'AUTH', 'mechanic@manthatech.com', 'Success', 'User login successful', '10.0.0.55', 'Safari 16.0 / macOS', NOW() - INTERVAL 25 MINUTE, NOW() - INTERVAL 25 MINUTE)");
            }
        } catch (Exception e) {
            System.err.println("Failed to seed dummy audit logs: " + e.getMessage());
        }
    }

    /**
     * Fetch audit logs with optional filters: action, entity type, date range, keyword search.
     */
    public List<Map<String, Object>> findAll(String action, String entity,
                                             String dateFilter, String search) {
        StringBuilder sql = new StringBuilder("SELECT * FROM audit_logs WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (action != null && !action.isBlank() && !action.equalsIgnoreCase("all")) {
            sql.append(" AND action = ?");
            params.add(action.toUpperCase());
        }
        if (entity != null && !entity.isBlank() && !entity.equalsIgnoreCase("all")) {
            sql.append(" AND resource_type = ?");
            params.add(entity.toUpperCase());
        }
        if (dateFilter != null) {
            switch (dateFilter) {
                case "24h" -> sql.append(" AND timestamp >= NOW() - INTERVAL 1 DAY");
                case "7d"  -> sql.append(" AND timestamp >= NOW() - INTERVAL 7 DAY");
                case "30d" -> sql.append(" AND timestamp >= NOW() - INTERVAL 30 DAY");
                default    -> { /* "all" or unknown → no filter */ }
            }
        }
        if (search != null && !search.isBlank()) {
            sql.append(" AND (performed_by LIKE ? OR resource_type LIKE ? OR action LIKE ? OR ip_address LIKE ?)");
            String like = "%" + search + "%";
            params.add(like); params.add(like); params.add(like); params.add(like);
        }

        sql.append(" ORDER BY timestamp DESC LIMIT 500");

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                Objects.requireNonNull(sql.toString()), params.toArray());
        return rows != null ? rows : new ArrayList<>();
    }

    /**
     * Insert a new audit log.
     */
    public void insert(AuditLogRequestDto dto) {
        jdbcTemplate.update(
            "INSERT INTO audit_logs (action, action_type, resource_type, entity_name, entity_id, " +
            "performed_by, ip_address, result, description, old_value, new_value, device_info, timestamp, created_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())",
            dto.getAction(),
            dto.getActionType(),
            dto.getResourceType(),
            dto.getEntityName(),
            dto.getEntityId(),
            dto.getPerformedBy(),
            dto.getIpAddress(),
            dto.getResult(),
            dto.getDescription(),
            dto.getOldValue(),
            dto.getNewValue(),
            dto.getDeviceInfo()
        );
    }
}
