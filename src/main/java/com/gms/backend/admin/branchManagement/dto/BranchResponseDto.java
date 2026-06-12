package com.gms.backend.admin.branchManagement.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class BranchResponseDto {

    private UUID id;
    private String branchName;
    private String branchCode;
    private String supervisor;
    private String location;
    private String address;
    private String city;
    private String state;
    private Integer employeeCount;
    private Double monthlyRevenue;
    private Double performancePercentage;
    private String status;
}