package com.gms.backend.superadmin.organizations.repository;
import com.gms.backend.superadmin.organizations.entity.OrganizationRevenue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RevenueRepository   extends JpaRepository<OrganizationRevenue, Long> {

    Optional<OrganizationRevenue> findByOrganizationId(Long organizationId);
}
