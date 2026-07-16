package com.gms.backend.superadmin.organizations.repository;

import com.gms.backend.superadmin.organizations.entity.OrganizationSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository("superadminOrganizationsOrganizationSettingsRepository")
public interface OrganizationSettingsRepository extends JpaRepository<OrganizationSettings, Long>{
    Optional<OrganizationSettings> findByOrganizationId(Long organizationId);
    void deleteByOrganizationId(Long organizationId);
}
