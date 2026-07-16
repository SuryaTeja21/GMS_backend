package com.gms.backend.admin.reportingAnalytics.repository;
import org.springframework.stereotype.Repository;

import com.gms.backend.admin.reportingAnalytics.entity.ReportingAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

@Repository("adminReportingAnalyticsRepository")
public interface ReportingAnalyticsRepository extends JpaRepository<ReportingAnalytics, Long> {

    List<ReportingAnalytics> findAllByOrderByMonthAsc();

    @Query("""
           SELECT MAX(r.revenue)
           FROM #{#entityName} r
           """)
    Double getPeakRevenue();

    @Query("""
           SELECT r
           FROM #{#entityName} r
           WHERE r.bestBranch = true
           """)
    ReportingAnalytics getBestBranch();

    @Query("""
           SELECT COUNT(DISTINCT r.month)
           FROM #{#entityName} r
           """)
    Long getMonthsTracked();

    @Query("""
           SELECT r
           FROM #{#entityName} r
           ORDER BY r.month
           """)
    List<ReportingAnalytics> getRevenueAnalysis();

    @Query("""
           SELECT r
           FROM #{#entityName} r
           WHERE r.branchName IS NOT NULL
           ORDER BY r.productivityPercentage DESC
           """)
    List<ReportingAnalytics> getBranchProductivity();
}