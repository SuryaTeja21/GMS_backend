package com.gms.backend.superadmin.dashboard.repository;

import com.gms.backend.superadmin.dashboard.entity.SystemAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("superadminDashboardSystemAlertRepository")
public interface SystemAlertRepository extends JpaRepository<SystemAlert, Long> {
}