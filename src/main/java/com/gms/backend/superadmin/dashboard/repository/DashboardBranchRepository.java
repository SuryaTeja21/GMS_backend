package com.gms.backend.superadmin.dashboard.repository;

import com.gms.backend.superadmin.dashboard.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository("dashboardBranchRepository")
public interface DashboardBranchRepository extends JpaRepository<Branch, Long> {

    // DASHBOARD MOCK DATA (SAFE - NO DB ERROR)
    default List<Map<String, Object>> revenueByBranch() {
        return List.of(
                Map.of("branch", "Hyderabad", "revenue", 50000),
                Map.of("branch", "Vijayawada", "revenue", 30000)
        );
    }

    default List<Map<String, Object>> topBranches() {
        return List.of(
                Map.of("branch", "Hyderabad", "revenue", 900000),
                Map.of("branch", "Vijayawada", "revenue", 800000)
        );
    }
}
