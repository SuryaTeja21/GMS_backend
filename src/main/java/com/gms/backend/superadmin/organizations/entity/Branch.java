package com.gms.backend.superadmin.organizations.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "SuperadminOrganizationsBranch")
@Table(name = "branch_master", indexes = {
    @Index(name = "idx_branch_org_id", columnList = "organizationId")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "branch_id")
    private Long branchId;

    private Long organizationId;

    private String branchCode;

    private String branchName;

    private String status;

    private String address;

    private String city;

    private String state;

    private String pincode;

    private String managerName;

    private String contactPhone;

    private String contactEmail;

    private Double latitude;

    private Double longitude;

    private String category;

    private Double rating;

    private Double performanceScore;

    private Integer employeeCount;

    private Double monthlyRevenue;

    private String parentBranch;

    private String description;

    private String gst;

    private String pan;

    private String tan;

    private String workingDays;

    private String startTime;

    private String endTime;

    private Integer breakDuration;

    private Integer serviceCapacity;

    private String holidays;

    private String shiftType;

    private String services;

    private Double partsMarkup;

    private Double laborRate;

    private Double maxDiscount;

    private String taxType;

}
