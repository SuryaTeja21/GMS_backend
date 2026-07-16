package com.gms.backend.superadmin.auditlogs.service;

import com.gms.backend.superadmin.auditlogs.repository.AuditLogJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import com.gms.backend.superadmin.auditlogs.dto.AuditLogRequestDto;

/**
 * AuditLogServiceImpl
 *
 * Thin service layer — delegates all SQL to AuditLogRepository.
 *
 * Frontend contract (auditLogs.js + useAuditLogs.js):
 *   GET /api/super-admin/audit-logs
 *       ?action=LOGIN&entity=AUTH&dateFilter=7d&search=admin
 *
 * Response fields expected by useAuditLogs.js:
 *   id, action, entity, userName, timestamp, ipAddress, result,
 *   description, entityId, oldValue, newValue, deviceInfo
 */
@Service("superadminAuditlogsAuditLogServiceImpl")
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private final AuditLogJdbcRepository auditLogRepository;

    @Override
    public List<Map<String, Object>> getAuditLogs(String action, String entity,
                                                   String dateFilter, String search) {
        List<Map<String, Object>> rows = auditLogRepository.findAll(action, entity, dateFilter, search);
        return rows != null ? normalizeRows(rows) : new ArrayList<>();
    }

    @Override
    public void createAuditLog(AuditLogRequestDto request) {
        auditLogRepository.insert(request);
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private List<Map<String, Object>> normalizeRows(List<Map<String, Object>> rows) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) result.add(normalizeRow(row));
        return result;
    }

    /**
     * Map raw DB row → frontend-friendly shape.
     * Handles multiple possible column names for the same logical field.
     */
    private Map<String, Object> normalizeRow(Map<String, Object> row) {
        Map<String, Object> n = new LinkedHashMap<>();

        // id (may be binary UUID)
        n.put("id", bytesToHex(row.get("id")));

        // action — prefer "action" column, fall back to "action_type"
        Object act = row.get("action");
        if (isEmpty(act)) act = row.get("action_type");
        n.put("action", act != null ? act.toString() : "");

        // entity — prefer "resource_type", then "entity_type", then "entity_name"
        Object resType = row.get("resource_type");
        if (isEmpty(resType)) resType = row.get("entity_type");
        if (isEmpty(resType)) resType = row.get("entity_name");
        n.put("entity", resType != null ? resType.toString() : "");

        // userName — employee_id is human-readable; performed_by may be binary UUID
        Object employeeId = row.get("employee_id");
        if (isEmpty(employeeId)) employeeId = row.get("employee_id");
        if (isEmpty(employeeId)) employeeId = row.get("user_id");
        Object perfBy  = row.get("performed_by");
        n.put("userName", (employeeId != null && !employeeId.toString().isBlank())
            ? "Staff #" + employeeId
            : bytesToHex(perfBy));
        n.put("userId", employeeId != null ? employeeId.toString() : "");

        // timestamp
        Object ts = row.get("timestamp");
        if (isEmpty(ts)) ts = row.get("performed_at");
        if (isEmpty(ts)) ts = row.get("created_at");
        n.put("timestamp", ts);

        // ipAddress
        n.put("ipAddress", row.getOrDefault("ip_address", ""));

        // result
        Object res = row.get("result");
        n.put("result", res != null ? res.toString() : "SUCCESS");

        // description / changes
        Object desc = row.get("description");
        if (isEmpty(desc)) desc = row.get("changes");
        n.put("description", desc != null ? desc.toString() : "");

        // entityId
        Object entId = row.get("resource_id");
        if (isEmpty(entId)) entId = row.get("entity_id");
        n.put("entityId", entId != null ? entId.toString() : "");

        // old/new values
        Object oldVal = row.get("old_value");
        if (isEmpty(oldVal)) oldVal = row.get("old_values");
        n.put("oldValue", oldVal);

        Object newVal = row.get("new_value");
        if (isEmpty(newVal)) newVal = row.get("new_values");
        n.put("newValue", newVal);

        // device info
        n.put("deviceInfo", row.getOrDefault("device_info", ""));

        return n;
    }

    private boolean isEmpty(Object o) {
        return o == null || o.toString().isBlank();
    }

    private String bytesToHex(Object val) {
        if (val == null) return "";
        if (val instanceof byte[]) {
            byte[] bytes = (byte[]) val;
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        }
        return val.toString();
    }

    // ── Mock fallback (used by controller when DB table is missing) ───────

    public List<Map<String, Object>> getMockAuditLogs() {
        List<Map<String, Object>> logs = new ArrayList<>();
        Object[][] entries = {
            {1L, "CREATE", "Organization", "Staff #101", "2025-06-19 08:00:00", "192.168.1.1",  "SUCCESS", "Created new organization ABC Corp",     "1",  null, "{\"name\":\"ABC Corp\"}"},
            {2L, "UPDATE", "Branch",       "Staff #102", "2025-06-19 09:15:00", "192.168.1.5",  "SUCCESS", "Updated branch status to Active",         "5",  "{\"status\":\"Inactive\"}", "{\"status\":\"Active\"}"},
            {3L, "DELETE", "User",         "Staff #101", "2025-06-19 10:00:00", "192.168.1.1",  "SUCCESS", "Deleted user account old@test.com",       "12", "{\"email\":\"old@test.com\"}", null},
            {4L, "LOGIN",  "AUTH",         "Staff #103", "2025-06-19 10:30:00", "192.168.1.10", "SUCCESS", "User login successful",                   "3",  null, null},
            {5L, "UPDATE", "Organization", "Staff #101", "2025-06-19 11:00:00", "192.168.1.1",  "SUCCESS", "Updated GST number for organization",     "2",  "{\"gst\":\"old\"}", "{\"gst\":\"new\"}"},
        };
        for (Object[] e : entries) {
            Map<String, Object> log = new LinkedHashMap<>();
            log.put("id", e[0]);         log.put("action", e[1]);
            log.put("entity", e[2]);     log.put("userName", e[3]);
            log.put("timestamp", e[4]);  log.put("ipAddress", e[5]);
            log.put("result", e[6]);     log.put("description", e[7]);
            log.put("entityId", e[8]);   log.put("oldValue", e[9]);
            log.put("newValue", e[10]);  log.put("deviceInfo", "");
            logs.add(log);
        }
        return logs;
    }
}
