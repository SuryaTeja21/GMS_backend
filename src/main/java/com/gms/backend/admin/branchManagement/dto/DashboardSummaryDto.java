package com.gms.backend.admin.branchManagement.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardSummaryDto {

    private Long totalBranches;
    private Long totalEmployees;
    private Double totalRevenue;
    private Double avgPerformance;
}