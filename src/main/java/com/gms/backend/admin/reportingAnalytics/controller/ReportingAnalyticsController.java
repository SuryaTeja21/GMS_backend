package com.gms.backend.admin.reportingAnalytics.controller;

import com.gms.backend.admin.reportingAnalytics.dto.BranchProductivityResponse;
import com.gms.backend.admin.reportingAnalytics.dto.DashboardSummaryResponse;
import com.gms.backend.admin.reportingAnalytics.dto.RevenueAnalysisResponse;
import com.gms.backend.admin.reportingAnalytics.service.ReportingAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminReportingAnalyticsController")
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportingAnalyticsController {

    private final ReportingAnalyticsService reportingAnalyticsService;

    @GetMapping("/dashboard-summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {
        return ResponseEntity.ok(
                reportingAnalyticsService.getDashboardSummary()
        );
    }

    @GetMapping("/revenue-analysis")
    public ResponseEntity<List<RevenueAnalysisResponse>> getRevenueAnalysis() {
        return ResponseEntity.ok(
                reportingAnalyticsService.getRevenueAnalysis()
        );
    }

    @GetMapping("/branch-productivity")
    public ResponseEntity<List<BranchProductivityResponse>> getBranchProductivity() {
        return ResponseEntity.ok(
                reportingAnalyticsService.getBranchProductivity()
        );
    }
}