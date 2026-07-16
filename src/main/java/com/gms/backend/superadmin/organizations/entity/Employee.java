package com.gms.backend.superadmin.organizations.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity(name = "SuperadminOrganizationsEmployee")
@Table(name = "employee_master")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long employeeId;

    @Column(name = "full_name")
    private String employeeName;

    @Column(name = "designation")
    private String designation;

    @Column(name = "employment_type")
    private String employmentType;

    @Column(name = "status")
    private String status;

    @Column(name = "document_links", columnDefinition = "TEXT")
    private String documentLinks;

    @Column(name = "address", columnDefinition = "TEXT")
    private String address;

    @Column(name = "bank_account_number")
    private String bankAccountNumber;

    @Column(name = "ifsc_code")
    private String ifscCode;

    @Column(name = "cancelled_cheque_link")
    private String cancelledChequeLink;

    @Column(name = "educational_certificates_link")
    private String educationalCertificatesLink;

    @Column(name = "experience_letters_link")
    private String experienceLettersLink;
}
