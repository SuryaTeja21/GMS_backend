package com.gms.backend.superadmin.organizations.repository;

import com.gms.backend.superadmin.organizations.entity.Compliance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ComplianceRepository  extends JpaRepository<Compliance, Long> {

    Optional<Compliance> findByOrganizationId(Long organizationId);
}
