package com.gms.backend.hr.employeemaster.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

/**
 * Maps to the "employee_master" table in gms_db.
 *
 * Clean column list after migrations:
 *   id, employee_id, full_name, email, phone, password, status,
 *   date_of_joining, base_salary, aadhaar_number, pan_number,
 *   employment_type, document_links, address, bank_account_number,
 *   ifsc_code, cancelled_cheque_link, educational_certificates_link,
 *   experience_letters_link, emergency_contact_number, reporting_to
 *
 * Security fields (managed by auth flow, not editable via HR):
 *   is_locked, lock_reason, locked_at, must_change_password,
 *   validity_days, validity_expires_at
 */
@Getter
@Setter
@Entity(name = "HrEmployeemasterEmployeeMasterEntity")
@Table(name = "employee_master")
public class EmployeeMasterEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Auto-generated unique employee code e.g. HYD2-E-1 */
    @Column(name = "user_code")
    private String userCode;

    // ── Core identity columns ────────────────────────────────────────────────

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(name = "role")
    private String role;

    @Column(nullable = false)
    private String email;

    @Column(name = "phone")
    private String phoneNumber;

    /** Auto-generated password on employee creation */
    @Column(name = "password")
    private String password;

    private String status;

    // ── HR-extended columns ──────────────────────────────────────────────────

    @Column(name = "date_of_joining")
    private String joiningDate;

    @Column(name = "base_salary")
    private Double monthlySalary;

    @Column(name = "aadhaar_number")
    private String aadhaarNumber;

    @Column(name = "pan_number")
    private String panNumber;

    @Column(name = "employment_type")
    private String employmentType;

    // ── Documents ────────────────────────────────────────────────────────────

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

    // ── Emergency & Reporting ─────────────────────────────────────────────────

    /** Stored in its own VARCHAR column (emergency_contact was JSON, now migrated) */
    @Column(name = "emergency_contact_number")
    private String emergencyContact;

    @Column(name = "reporting_to")
    private String reportingTo;

    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "branch_id")
    private Long branchId;

    // ── @Transient — computed, not stored ────────────────────────────────────

    @Transient private String employeeCode;
    @Transient private String firstName;
    @Transient private String lastName;
    @Transient private String shiftName;
    @Transient private Long designationId;
    @Transient private Long reportingManagerId;
}