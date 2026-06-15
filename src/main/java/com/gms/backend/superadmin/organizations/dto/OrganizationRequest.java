package com.gms.backend.superadmin.organizations.dto;

import lombok.Data;

@Data
public class OrganizationRequest {

    private String organizationCode;
    private String organizationName;
    private String gstNumber;
    private String financialYear;
    private String address;
    private String city;
    private String state;
    private String country;
}