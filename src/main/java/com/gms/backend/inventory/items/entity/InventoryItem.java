package com.gms.backend.inventory.items.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity(name = "InventoryItemsInventoryItem")
@Table(name = "items")
@Data
public class InventoryItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(unique = true)
    private String sku;


    private String itemName;

    private String category;


    private BigDecimal costPrice;


    private BigDecimal sellingPrice;


    private Integer stockQuantity;


    private Integer minStock;


    private Integer maxStock;


    private String imageUrl;

    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "reorder_point")
    private Integer reorderPoint;

    private String status;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();
}