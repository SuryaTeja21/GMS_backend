package com.gms.backend.inventory.reports.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity(name = "InventoryReportsStockBatch")
@Table(name = "stock_batches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;


    private String batchNumber;


    private LocalDate receivedDate;


    private LocalDate expiryDate;

    private Integer quantity;


    private Integer remainingQuantity;


    private BigDecimal unitCost;
}
