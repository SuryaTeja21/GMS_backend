package com.gms.backend.admin.inventoryParts.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity(name = "AdminInventorypartsInventoryEntity")
@Table(name = "inventory")
@Data
public class InventoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column( nullable = false)
    private Integer organizationId;

    @Column( nullable = false)
    private Integer branchId;

    @Column( nullable = false)
    private String partName;

    @Column(unique = true)
    private String sku;

    private String category;

    private Integer quantity;


    private Integer reorderLevel;


    private BigDecimal unitPrice;


    private LocalDateTime lastRestocked;


    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}