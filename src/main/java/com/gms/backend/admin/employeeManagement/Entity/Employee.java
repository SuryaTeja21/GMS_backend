package com.gms.backend.admin.employeeManagement.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity(name = "AdminEmployeemanagementEmployee")
@Table(name = "employee")
@Data
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long employeeId;

    @Column(unique = true, nullable = false)
    private String employeeCode;

    @Column(nullable = false)
    private String employeeName;

    @Column(nullable = false)
    private String role;

    @Column(nullable = false)
    private String branch;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String mobile;

    private Double productivity = 0.0;

    private String status = "ACTIVE";

    private LocalDate joiningDate;

}