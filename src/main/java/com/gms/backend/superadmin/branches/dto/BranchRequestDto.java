package com.gms.backend.superadmin.branches.dto;

import lombok.Data;

/**
 * DTO for creating / updating a branch.
 * Field names match the JSON keys sent by the React frontend.
 */
@Data
public class BranchRequestDto {
    private Long   organizationId;
    private String branchCode;
    private String branchName;
    private String category;
    private String status;       // "Active" | "Inactive"
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String managerName;
    private String contactPhone;
    private String contactEmail;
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
    private Double latitude;
    private Double longitude;
    private Boolean isInfoAccurate;
    private Boolean isDetailsVerified;
    private Boolean isActionUnderstood;
}
