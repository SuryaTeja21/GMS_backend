package com.gms.backend.superadmin.organizations.repository;

import com.gms.backend.superadmin.organizations.entity.Compliance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import java.util.Optional;

@Repository("superadminOrganizationsComplianceRepository")
public interface ComplianceRepository  extends JpaRepository<Compliance, Long> {

    Optional<Compliance> findByOrganizationId(Long organizationId);

    void deleteByOrganizationId(Long organizationId);

    @Query("SELECT AVG(c.compliancePercentage) FROM #{#entityName} c")
    Double getAverageCompliancePercentage();
}
