package com.gms.backend.superadmin.organizations.repository;
import com.gms.backend.superadmin.organizations.entity.AuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("superadminOrganizationsAuditLogRepository")
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {
}
