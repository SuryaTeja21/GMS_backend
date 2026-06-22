package com.gms.backend.superadmin.branches.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "branch_master")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BranchEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Long id;

    @Column(name = "branch_code")
    private String branchCode;

    @Column(name = "branch_name")
    private String branchName;

    @Column(name = "organization_id")
    private Long organizationId;

    private String status;
    private String address;
    private String city;
    private String state;
    private String pincode;

    @Column(name = "manager_name")
    private String managerName;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    private Double latitude;
    private Double longitude;
    private String category;
    private Double rating;

    @Column(name = "performance_score")
    private Double performanceScore;

    @Column(name = "employee_count")
    private Integer employeeCount;

    @Column(name = "monthly_revenue")
    private Double monthlyRevenue;

    @Column(name = "parent_branch")
    private String parentBranch;

    private String description;
    private String gst;
    private String pan;
    private String tan;

    @Column(name = "working_days")
    private String workingDays;

    @Column(name = "start_time")
    private String startTime;

    @Column(name = "end_time")
    private String endTime;

    @Column(name = "break_duration")
    private Integer breakDuration;

    @Column(name = "service_capacity")
    private Integer serviceCapacity;

    private String holidays;

    @Column(name = "shift_type")
    private String shiftType;

    private String services;

    @Column(name = "parts_markup")
    private Double partsMarkup;

    @Column(name = "labor_rate")
    private Double laborRate;

    @Column(name = "max_discount")
    private Double maxDiscount;

    @Column(name = "tax_type")
    private String taxType;

    @Column(name = "is_info_accurate")
    private Boolean isInfoAccurate;

    @Column(name = "is_details_verified")
    private Boolean isDetailsVerified;

    @Column(name = "is_action_understood")
    private Boolean isActionUnderstood;
}