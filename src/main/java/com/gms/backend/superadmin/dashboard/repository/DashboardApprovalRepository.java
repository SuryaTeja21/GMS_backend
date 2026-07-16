package com.gms.backend.superadmin.dashboard.repository;

import com.gms.backend.superadmin.dashboard.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("dashboardApprovalRepository")
public interface DashboardApprovalRepository extends JpaRepository<Approval, Long> {

    long countByStatus(String status);
}
