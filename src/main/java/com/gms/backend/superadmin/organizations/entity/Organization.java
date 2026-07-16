package com.gms.backend.superadmin.organizations.entity;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity(name = "SuperadminOrganizationsOrganization")
@Table(name = "organization_master")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Organization {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long organizationId;

    @Column(nullable = false, unique = true)
    private String organizationCode;

    @Column(nullable = false)
    private String organizationName;

    private String uuid;

    private String gstNumber;

    private String financialYear;

    private String address;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}

