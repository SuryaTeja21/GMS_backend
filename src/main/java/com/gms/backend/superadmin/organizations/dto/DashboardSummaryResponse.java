package com.gms.backend.superadmin.organizations.dto;

import lombok.Data;

@Data
public class DashboardSummaryResponse {

    private Long totalOrganizations;
    private Long totalBranches;
    private Double totalRevenue;
    private Double complianceRate;
}