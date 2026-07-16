package com.gms.backend.admin.branchManagement.dto;

import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class BranchResponseDto {

    private Long id;
    private String branchName;
    private String branchCode;
    private String supervisor;
    private String location;
    private String address;
    private String city;
    private String state;
    private Integer employees;
    private Double revenue;
    private Double performance;
    private String status;
    
    // Additional Operational & Compliance details
    private String gst;
    private String pan;
    private String tan;
    private String contactPhone;
    private String contactEmail;
    private String startTime;
    private String endTime;
    private String workingDays;
}