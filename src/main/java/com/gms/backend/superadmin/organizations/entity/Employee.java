package com.gms.backend.superadmin.organizations.entity;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employee_master", indexes = {
    @Index(name = "idx_employee_org_id", columnList = "organizationId")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long employeeId;

    private Long organizationId;

    private Long branchId;

    private String employeeName;

    private String designation;

    private String status;
}
