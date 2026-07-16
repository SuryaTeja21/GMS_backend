package com.gms.backend.superadmin.organizations.repository;
import com.gms.backend.superadmin.organizations.entity.OrganizationRevenue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.Query;
import java.util.List;

@Repository("superadminOrganizationsRevenueRepository")
public interface RevenueRepository   extends JpaRepository<OrganizationRevenue, Long> {

    Optional<OrganizationRevenue> findByOrganizationId(Long organizationId);

    void deleteByOrganizationId(Long organizationId);

    @Query("SELECT r.organizationId, r.annualRevenue FROM #{#entityName} r")
    List<Object[]> getRevenuesGroupedByOrganization();

    @Query("SELECT SUM(r.annualRevenue) FROM #{#entityName} r")
    Double getTotalRevenueSum();
}
