package com.gms.backend.superadmin.organizations.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "branch_master")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Branch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long branchId;

    private Long organizationId;

    private String branchCode;

    private String branchName;

    private String status;

}
