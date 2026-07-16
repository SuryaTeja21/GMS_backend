package com.gms.backend.superadmin.organizations.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity(name = "SuperadminOrganizationsCompliance")
@Table(name = "compliance_master")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Compliance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long complianceId;

    private Long organizationId;

    private Double compliancePercentage;

    private String auditStatus;

    private LocalDate lastAuditDate;
}
