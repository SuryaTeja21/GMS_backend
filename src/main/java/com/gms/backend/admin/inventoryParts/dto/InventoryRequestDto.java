package com.gms.backend.admin.inventoryParts.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class InventoryRequestDto {

    private Integer organizationId;
    private Integer branchId;

    private String partName;
    private String sku;
    private String category;

    private Integer quantity;
    private Integer reorderLevel;

    private BigDecimal unitPrice;
}