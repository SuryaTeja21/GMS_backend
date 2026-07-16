package com.gms.backend.superadmin.dashboard.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity(name = "DashboardBranch")
@Table(name = "branch_master")
@Data
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Long id;


    private String branchName;

    @Column(name = "address")
    private String branchAddress;

    @Column(name = "city")
    private String branchCity;

    @Column(name = "pincode")
    private String branchZipcode;

    @Column(name = "rating")
    private Double branchRating;

    @Column(name = "latitude")
    private Double branchLatitude;

    @Column(name = "longitude")
    private Double branchLongitude;


    private LocalDateTime createdAt;


    private LocalDateTime updatedAt;


    private Long organizationId;


    private String branchCode;


    private String category;


    private Long supervisorId;


    private String status;


    private Double performanceScore;
}