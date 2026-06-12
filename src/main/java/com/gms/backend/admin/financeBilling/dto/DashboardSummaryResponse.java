package com.gms.backend.admin.financeBilling.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class DashboardSummaryResponse {

    private BigDecimal totalRevenue;
    private BigDecimal monthlyRevenue;
    private BigDecimal pendingPayments;
    private BigDecimal taxCollected;
    private BigDecimal profit;
}