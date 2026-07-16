package com.gms.backend.superadmin.organizations.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity(name = "SuperadminOrganizationsOrganizationSettings")
@Table(name = "organization_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class OrganizationSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long settingId;

    private Long organizationId;

    private Boolean enablePayroll;

    private Boolean enableAttendance;

    private Integer maxBranches;

    private Integer maxUsers;
}
