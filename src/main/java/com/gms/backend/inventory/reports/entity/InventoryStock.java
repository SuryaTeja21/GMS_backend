package com.gms.backend.inventory.reports.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "InventoryReportsInventoryStock")
@Table(name = "stock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "item_id")
    private Item item;


    private Integer currentStock;


    private Integer reservedStock;


    private Integer availableStock;
}
