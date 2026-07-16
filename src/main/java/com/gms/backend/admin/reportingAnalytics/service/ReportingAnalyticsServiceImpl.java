package com.gms.backend.admin.reportingAnalytics.service;



import com.gms.backend.admin.reportingAnalytics.dto.*;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.List;

@Service("adminReportingAnalyticsServiceImpl")
@RequiredArgsConstructor
public class ReportingAnalyticsServiceImpl implements ReportingAnalyticsService {

    @Override
    public DashboardSummaryResponse getDashboardSummary() {

        return DashboardSummaryResponse.builder()
                .peakRevenue("₹4.2L")
                .growthRate("15%")
                .bestBranch("95%")
                .monthsTracked(6)
                .build();
    }

    @Override
    public List<RevenueAnalysisResponse> getRevenueAnalysis() {

        return List.of(
                new RevenueAnalysisResponse("Jan", "₹3.2L"),
                new RevenueAnalysisResponse("Feb", "₹2.8L"),
                new RevenueAnalysisResponse("Mar", "₹3.5L"),
                new RevenueAnalysisResponse("Apr", "₹3.1L"),
                new RevenueAnalysisResponse("May", "₹3.8L"),
                new RevenueAnalysisResponse("Jun", "₹4.2L")
        );
    }

    @Override
    public List<BranchProductivityResponse> getBranchProductivity() {

        return List.of(
                new BranchProductivityResponse("Mumbai Central", 92),
                new BranchProductivityResponse("Delhi NCR", 88),
                new BranchProductivityResponse("Bangalore Tech", 95),
                new BranchProductivityResponse("Chennai Marina", 85)
        );
    }
}
