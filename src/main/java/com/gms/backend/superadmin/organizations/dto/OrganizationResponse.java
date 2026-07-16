package com.gms.backend.superadmin.organizations.dto;

import lombok.Data;

@Data
public class OrganizationResponse {

    private Long organizationId;
    private String organizationCode;
    private String organizationName;
    private String uuid;
    private String gstNumber;
    private String financialYear;
    private Long branchCount;
    private Long employeeCount;
    private Double revenue;
    private String status;
    private String address;
}