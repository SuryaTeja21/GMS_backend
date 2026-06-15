package com.gms.backend.admin.inventoryParts.dto;



import lombok.Data;

import java.math.BigDecimal;

@Data
public class InventoryDashboardDto {

    private Long totalItems;
    private Long lowStockAlerts;
    private Long totalUnits;
    private BigDecimal totalValue;
}
