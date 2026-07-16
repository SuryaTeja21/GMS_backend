package com.gms.backend.superadmin.organizations.dto;

import lombok.Data;

@Data
public class OrganizationSettingsResponse {

    private Boolean enablePayroll;

    private Boolean enableAttendance;

    private Integer maxBranches;

    private Integer maxUsers;
}
