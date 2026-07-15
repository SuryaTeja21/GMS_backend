package com.gms.backend.inventory.dashboard.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "InventoryItemDashboard")
@Table(name = "inventory_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sku;

    @Column(name = "item_name")
    private String itemName;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "current_stock")
    private Integer currentStock;

    @Column(name = "max_stock")
    private Integer maxStock;

    @Column(name = "reorder_level")
    private Integer reorderLevel;

    @Column(name = "stock_status")
    private String stockStatus;
}