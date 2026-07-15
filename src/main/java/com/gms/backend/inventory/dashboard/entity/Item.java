package com.gms.backend.inventory.dashboard.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity(name = "ItemDashboard")
@Table(name = "items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long itemId;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "sku_code")
    private String skuCode;

    @Column(name = "current_stock")
    private Integer currentStock;

    @Column(name = "minimum_stock")
    private Integer minimumStock;

    @Column(name = "reorder_level")
    private Integer reorderLevel;

    @Column(name = "maximum_stock")
    private Integer maximumStock;

    @Column(name = "unit_price")
    private BigDecimal unitPrice;

    @Column(name = "selling_price")
    private BigDecimal sellingPrice;

    @Column(name = "item_image")
    private String itemImage;

    @Column(name = "status")
    private String status;
}
