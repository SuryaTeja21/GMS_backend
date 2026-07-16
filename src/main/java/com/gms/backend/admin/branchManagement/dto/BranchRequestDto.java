package com.gms.backend.admin.branchManagement.dto;

import lombok.Data;

@Data
public class BranchRequestDto {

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
}