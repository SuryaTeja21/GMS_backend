package com.gms.backend.admin.reportingAnalytics.repository;

import com.gms.backend.admin.reportingAnalytics.entity.ReportingAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReportingAnalyticsRepository extends JpaRepository<ReportingAnalytics, Long> {

    List<ReportingAnalytics> findAllByOrderByMonthAsc();

    @Query("""
           SELECT MAX(r.revenue)
           FROM ReportingAnalytics r
           """)
    Double getPeakRevenue();

    @Query("""
           SELECT r
           FROM ReportingAnalytics r
           WHERE r.bestBranch = true
           """)
    ReportingAnalytics getBestBranch();

    @Query("""
           SELECT COUNT(DISTINCT r.month)
           FROM ReportingAnalytics r
           """)
    Long getMonthsTracked();

    @Query("""
           SELECT r
           FROM ReportingAnalytics r
           ORDER BY r.month
           """)
    List<ReportingAnalytics> getRevenueAnalysis();

    @Query("""
           SELECT r
           FROM ReportingAnalytics r
           WHERE r.branchName IS NOT NULL
           ORDER BY r.productivityPercentage DESC
           """)
    List<ReportingAnalytics> getBranchProductivity();
}