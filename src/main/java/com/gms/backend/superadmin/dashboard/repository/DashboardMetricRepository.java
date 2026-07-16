package com.gms.backend.superadmin.dashboard.repository;

import com.gms.backend.superadmin.dashboard.entity.DashboardMetric;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("superadminDashboardDashboardMetricRepository")
public interface DashboardMetricRepository extends JpaRepository<DashboardMetric, Long> {
}