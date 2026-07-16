package com.gms.backend.superadmin.auditlogs.repository;

/**
 * @deprecated Replaced by {@link AuditLogJdbcRepository} to avoid Spring bean
 * name conflict with the JPA AuditLogRepository in the organizations package.
 * This file is not a Spring bean.
 */
public class AuditLogRepository {
    // intentionally empty — use AuditLogJdbcRepository instead
}
