package com.gms.backend.admin.branchManagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "branches")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Branch {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "branch_name")
    private String branchName;

    @Column(name = "branch_code")
    private String branchCode;

    @Column(name = "address")
    private String address;

    @Column(name = "city")
    private String city;

    @Column(name = "state")
    private String state;

    @Column(name = "employee_count")
    private Integer employeeCount;

    @Column(name = "location")
    private String location;

    @Column(name = "monthly_revenue")
    private Double monthlyRevenue;

    @Column(name = "performance_percentage")
    private Double performancePercentage;

    @Column(name = "status")
    private String status;

    @Column(name = "supervisor")
    private String supervisor;

    @Column(name = "is_active")
    private Boolean active;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}