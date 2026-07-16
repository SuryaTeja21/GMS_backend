package com.gms.backend.hr.employeemaster.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmployeeMasterResponseDto {

    private Long id;
    private String employeeCode;
    private String fullName;
    private String role;
    private String email;
    private String phoneNumber;
    private String emergencyContact;
    private String address;
    private String joiningDate;
    private Double monthlySalary;
    private String status;
    private String aadhaarNumber;
    private String panNumber;
    private String documentLinks;
    private String bankAccountNumber;
    private String ifscCode;
    private String cancelledChequeLink;
    private String educationalCertificatesLink;
    private String experienceLettersLink;
    private String reportingTo;
    private Long branchId;
    private String branchName;
}