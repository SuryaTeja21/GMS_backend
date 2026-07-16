package com.gms.backend.superadmin.organizations.repository;


import com.gms.backend.superadmin.organizations.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("superadminOrganizationsOrganizationRepository")
public interface OrganizationRepository extends JpaRepository<Organization, Long> {

    List<Organization> findByOrganizationNameContainingIgnoreCase(String keyword);

    boolean existsByOrganizationCode(String organizationCode);

    boolean existsByGstNumber(String gstNumber);
}
