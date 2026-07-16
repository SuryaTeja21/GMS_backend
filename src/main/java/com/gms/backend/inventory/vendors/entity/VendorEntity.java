package com.gms.backend.inventory.vendors.entity;


import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity(name = "InventoryVendorsVendorEntity")
@Table(name = "vendors")
@Data
public class VendorEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column( unique = true)
    private String vendorCode;


    private String vendorName;


    private String phone;

    private String email;

    private String address;


    private String gstNumber;


    private String paymentTerms;

    private String tier;

    private String status;

    @Column(name = "total_pos")
    private Integer totalPos = 0;

    @Column(name = "on_time_percentage")
    private Double onTimePercentage = 0.0;

    private Double rating = 0.0;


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


