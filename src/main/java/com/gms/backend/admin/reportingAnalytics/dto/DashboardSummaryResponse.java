package com.gms.backend.admin.reportingAnalytics.dto;


import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {

    private String peakRevenue;
    private String growthRate;
    private String bestBranch;
    private Integer monthsTracked;
}
