package com.gms.backend.superadmin.organizations.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "organization_revenue")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class OrganizationRevenue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long revenueId;

    private Long organizationId;

    private Double monthlyRevenue;

    private Double annualRevenue;

}
