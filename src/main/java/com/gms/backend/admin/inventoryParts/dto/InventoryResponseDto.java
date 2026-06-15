package com.gms.backend.admin.inventoryParts.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class InventoryResponseDto {

    private Integer id;

    private Integer organizationId;
    private Integer branchId;

    private String partName;
    private String sku;
    private String category;

    private Integer quantity;
    private Integer reorderLevel;

    private BigDecimal unitPrice;

    private String status;

    private LocalDateTime lastRestocked;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
