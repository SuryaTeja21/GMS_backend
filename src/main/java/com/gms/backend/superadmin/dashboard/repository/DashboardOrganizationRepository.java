package com.gms.backend.superadmin.dashboard.repository;

import com.gms.backend.superadmin.dashboard.entity.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("dashboardOrganizationRepository")
public interface DashboardOrganizationRepository extends JpaRepository<Organization, Long> {
}
