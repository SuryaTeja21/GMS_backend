package com.gms.backend.admin.reportingAnalytics.service;



import com.gms.backend.admin.reportingAnalytics.dto.*;

import java.util.List;

public interface ReportingAnalyticsService {

    DashboardSummaryResponse getDashboardSummary();

    List<RevenueAnalysisResponse> getRevenueAnalysis();

    List<BranchProductivityResponse> getBranchProductivity();
}
