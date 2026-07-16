package com.gms.backend.inventory.reports.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity(name = "InventoryReportsItem")
@Table(name = "items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String sku;


    private String itemName;

    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    private String description;


    private BigDecimal costPrice;


    private BigDecimal sellingPrice;


    private String imageUrl;


    private Integer reorderLevel;
}
