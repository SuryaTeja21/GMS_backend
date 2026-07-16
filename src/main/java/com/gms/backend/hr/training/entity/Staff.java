package com.gms.backend.hr.training.entity;
import jakarta.persistence.*;
import lombok.Data;
@Entity(name = "HrTrainingStaff")
@Table(name = "employee_master")
@Data
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name")
    private String fullName;


    @Column(name = "designation")
    private String designation;

    @Column(name = "email")
    private String email;

    @Column(name = "phone")
    private String phone;

    @Column(name = "status")
    private String status;

    @Column(name = "password")
    private String password = "123456";

    @Column(name = "role")
    private String role = "EMPLOYEE";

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