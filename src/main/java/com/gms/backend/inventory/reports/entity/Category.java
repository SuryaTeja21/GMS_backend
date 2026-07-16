package com.gms.backend.inventory.reports.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "InventoryReportsCategory")
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private String categoryName;

    private String description;


    private String colorCode;
}
