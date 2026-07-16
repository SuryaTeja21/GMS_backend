package com.gms.backend.admin.employeeManagement.Dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeeDto {

    private Long employeeId;

    private String employeeCode;

    private String employeeName;

    private String role;

    private String branch;

    private String email;

    private String mobile;

    private Double productivity;

    private String status;

    private LocalDate joiningDate;

}