package com.gms.backend.superadmin.dashboard.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "branch")
@Data
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Long id;

    @Column(name = "branch_name")
    private String branchName;

    @Column(name = "branch_address")
    private String branchAddress;

    @Column(name = "branch_city")
    private String branchCity;

    @Column(name = "branch_zipcode")
    private String branchZipcode;

    @Column(name = "branch_rating")
    private Double branchRating;

    @Column(name = "branch_latitude")
    private Double branchLatitude;

    @Column(name = "branch_longitude")
    private Double branchLongitude;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "organization")
    private String organization;

    @Column(name = "branch_code")
    private String branchCode;

    @Column(name = "category")
    private String category;

    @Column(name = "supervisor_id")
    private Long supervisorId;

    @Column(name = "status")
    private String status;

    @Column(name = "performance")
    private String performance;
}