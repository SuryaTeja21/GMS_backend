package com.gms.backend.hr.employeemaster.service.impl;

import com.gms.backend.hr.employeemaster.dto.EmployeeMasterRequestDto;
import com.gms.backend.hr.employeemaster.dto.EmployeeMasterResponseDto;
import com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity;
import com.gms.backend.hr.employeemaster.repository.EmployeeMasterRepository;
import com.gms.backend.hr.employeemaster.service.EmployeeMasterService;
import com.gms.backend.superadmin.userAccess.repository.UserJdbcRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service("hrServiceEmployeeMasterServiceImpl")
@SuppressWarnings("all")
public class EmployeeMasterServiceImpl implements EmployeeMasterService {

    @Autowired
    private EmployeeMasterRepository employeeMasterRepository;

    @Autowired
    @org.springframework.beans.factory.annotation.Qualifier("superadminOrganizationsBranchRepository")
    private com.gms.backend.superadmin.organizations.repository.BranchRepository branchRepository;

    @Autowired
    @org.springframework.beans.factory.annotation.Qualifier("superadminOrganizationsOrganizationRepository")
    private com.gms.backend.superadmin.organizations.repository.OrganizationRepository organizationRepository;

    @Autowired
    private UserJdbcRepository userJdbcRepository;

    // ─────────────────────────────────────────────────────────────────────────
    // Helper: entity → response DTO
    // ─────────────────────────────────────────────────────────────────────────
    private EmployeeMasterResponseDto toDto(EmployeeMasterEntity e) {
        EmployeeMasterResponseDto dto = new EmployeeMasterResponseDto();
        dto.setId(e.getId());
        dto.setFullName(e.getFullName());
        dto.setRole(e.getRole());     // staff.role
        dto.setEmail(e.getEmail());
        dto.setPhoneNumber(e.getPhoneNumber());     // staff.phone
        dto.setStatus(e.getStatus());
        dto.setJoiningDate(e.getJoiningDate());     // staff.date_of_joining
        dto.setMonthlySalary(e.getMonthlySalary()); // staff.base_salary
        // Aadhaar & PAN — persisted in staff.aadhaar_number / staff.pan_number
        dto.setAadhaarNumber(e.getAadhaarNumber());
        dto.setPanNumber(e.getPanNumber());
        dto.setDocumentLinks(e.getDocumentLinks());
        
        // Map new fields
        dto.setAddress(e.getAddress());
        dto.setBankAccountNumber(e.getBankAccountNumber());
        dto.setIfscCode(e.getIfscCode());
        dto.setCancelledChequeLink(e.getCancelledChequeLink());
        dto.setEducationalCertificatesLink(e.getEducationalCertificatesLink());
        dto.setExperienceLettersLink(e.getExperienceLettersLink());
        dto.setEmergencyContact(e.getEmergencyContact());
        dto.setEmployeeCode(e.getUserCode());
        dto.setReportingTo(e.getReportingTo());
        dto.setBranchId(e.getBranchId());
        if (e.getBranchId() != null) {
            com.gms.backend.superadmin.organizations.entity.Branch branch = branchRepository.findById(e.getBranchId()).orElse(null);
            if (branch != null) {
                dto.setBranchName(branch.getBranchName());
            }
        }
        return dto;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // CREATE
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public String createEmployee(EmployeeMasterRequestDto req) {

        EmployeeMasterEntity e = new EmployeeMasterEntity();

        e.setFullName(req.getFullName() != null ? req.getFullName() : "");
        e.setEmail(req.getEmail() != null ? req.getEmail() : "");
        e.setPhoneNumber(req.getPhoneNumber());
        e.setRole(req.getRole());
        e.setStatus(req.getStatus() != null ? req.getStatus() : "ACTIVE");
        e.setJoiningDate(req.getJoiningDate());
        e.setMonthlySalary(req.getMonthlySalary());

        // ── Aadhaar & PAN ─────────────────────────────────────────────
        e.setAadhaarNumber(req.getAadhaarNumber());
        e.setPanNumber(req.getPanNumber());

        // ── Auto-generate password: EMP + last4 of phone + @GMS ───────────
        String phone = req.getPhoneNumber() != null ? req.getPhoneNumber() : "0000";
        String last4 = phone.length() >= 4 ? phone.substring(phone.length() - 4) : phone;
        String autoPassword = "EMP" + last4 + "@GMS";
        e.setPassword(autoPassword);

        // ── Generate employee code from Designation ─────────────────────
        if (req.getBranchId() != null) {
            e.setBranchId(req.getBranchId());
            com.gms.backend.superadmin.organizations.entity.Branch branch = branchRepository.findById(req.getBranchId()).orElse(null);
            if (branch != null) {
                e.setOrganizationId(branch.getOrganizationId());
            }
        }
        if (e.getOrganizationId() == null) {
            e.setOrganizationId(1L); // default organization
        }

        String prefix = "EMP";
        if (req.getRole() != null) {
            String desig = req.getRole().trim().toUpperCase();
            if (desig.contains("SERVICE ADVISOR")) {
                prefix = "SA";
            } else if (desig.contains("MECHANIC")) {
                prefix = "MEC";
            } else if (desig.contains("INVENTORY")) {
                prefix = "INV";
            } else if (desig.contains("HR")) {
                prefix = "HR";
            } else if (desig.contains("ADMIN")) {
                prefix = "ADM";
            } else {
                prefix = desig.length() >= 3 ? desig.substring(0, 3) : desig;
            }
        }

        long count = employeeMasterRepository.count() + 1;
        String userCode = String.format("%s-%02d", prefix, count);
        e.setUserCode(userCode);

        // ── Address, Bank, Emergency & Reporting ──────────────────────
        e.setAddress(req.getAddress());
        e.setBankAccountNumber(req.getBankAccountNumber());
        e.setIfscCode(req.getIfscCode());
        e.setEmergencyContact(req.getEmergencyContact());
        e.setReportingTo(req.getReportingTo());

        employeeMasterRepository.save(e);

        // ── Auto-generate user account in admin table ────────────────────
        try {
            userJdbcRepository.create(
                e.getFullName(),
                e.getEmail(),
                req.getRole() != null && !req.getRole().isBlank() ? req.getRole() : "Mechanic", // Default to Mechanic or role
                "Active",
                autoPassword,
                false, // MFA disabled by default
                365,   // validity
                e.getBranchId(),
                e.getUserCode(),
                req.getPhoneNumber() != null ? req.getPhoneNumber() : ""
            );
        } catch (Exception ex) {
            System.err.println("Failed to auto-create user for employee: " + ex.getMessage());
        }

        return "Employee Created Successfully";
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ ALL
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public List<EmployeeMasterResponseDto> getAllEmployees() {
        List<EmployeeMasterResponseDto> result = new ArrayList<>();
        for (EmployeeMasterEntity e : employeeMasterRepository.findAll()) {
            result.add(toDto(e));
        }
        return result;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // READ ONE
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public EmployeeMasterResponseDto getEmployeeById(Long id) {
        return employeeMasterRepository.findById(id)
                .map(this::toDto)
                .orElse(null);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPDATE
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public String updateEmployee(Long id, EmployeeMasterRequestDto req) {

        Optional<EmployeeMasterEntity> opt = employeeMasterRepository.findById(id);
        if (opt.isEmpty()) return "Employee Not Found";

        EmployeeMasterEntity e = opt.get();

        if (req.getFullName()     != null) e.setFullName(req.getFullName());
        if (req.getEmail()        != null) e.setEmail(req.getEmail());
        if (req.getPhoneNumber()  != null) e.setPhoneNumber(req.getPhoneNumber());
        if (req.getRole()  != null) e.setRole(req.getRole());
        if (req.getStatus()       != null) e.setStatus(req.getStatus());
        if (req.getJoiningDate()  != null) e.setJoiningDate(req.getJoiningDate());
        if (req.getMonthlySalary()!= null) e.setMonthlySalary(req.getMonthlySalary());

        // ── Update Aadhaar & PAN if provided ──────────────────────────────
        if (req.getAadhaarNumber() != null) e.setAadhaarNumber(req.getAadhaarNumber());
        if (req.getPanNumber()     != null) e.setPanNumber(req.getPanNumber());

        if (req.getAddress() != null) e.setAddress(req.getAddress());
        if (req.getBankAccountNumber() != null) e.setBankAccountNumber(req.getBankAccountNumber());
        if (req.getIfscCode() != null) e.setIfscCode(req.getIfscCode());
        if (req.getEmergencyContact() != null) e.setEmergencyContact(req.getEmergencyContact());
        if (req.getReportingTo() != null && !req.getReportingTo().isBlank()) e.setReportingTo(req.getReportingTo());

        if (req.getBranchId() != null) {
            e.setBranchId(req.getBranchId());
            com.gms.backend.superadmin.organizations.entity.Branch branch = branchRepository.findById(req.getBranchId()).orElse(null);
            if (branch != null) {
                e.setOrganizationId(branch.getOrganizationId());
            }
        }

        employeeMasterRepository.save(e);
        return "Employee Updated Successfully";
    }

    // ─────────────────────────────────────────────────────────────────────────
    // DELETE
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public String deleteEmployee(Long id) {
        if (!employeeMasterRepository.existsById(id)) return "Employee Not Found";
        employeeMasterRepository.deleteById(id);
        return "Employee Deleted Successfully";
    }

    // ─────────────────────────────────────────────────────────────────────────
    // UPLOAD DOCUMENTS
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public String uploadDocuments(Long id, 
                           org.springframework.web.multipart.MultipartFile aadharFile,
                           org.springframework.web.multipart.MultipartFile panFile,
                           org.springframework.web.multipart.MultipartFile chequeFile,
                           org.springframework.web.multipart.MultipartFile educationalCertificates,
                           org.springframework.web.multipart.MultipartFile experienceLetters) {
        
        Optional<EmployeeMasterEntity> opt = employeeMasterRepository.findById(id);
        if (opt.isEmpty()) return "Employee Not Found";

        EmployeeMasterEntity e = opt.get();

        try {
            java.nio.file.Path uploadDir = java.nio.file.Paths.get("uploads/employee-docs");
            if (!java.nio.file.Files.exists(uploadDir)) {
                java.nio.file.Files.createDirectories(uploadDir);
            }

            String currentLinks = e.getDocumentLinks();
            if (aadharFile != null && !aadharFile.isEmpty()) {
                String aadharLink = saveFile(id, aadharFile, uploadDir);
                currentLinks = updateJsonArray(currentLinks, aadharLink, 0);
            }
            if (panFile != null && !panFile.isEmpty()) {
                String panLink = saveFile(id, panFile, uploadDir);
                currentLinks = updateJsonArray(currentLinks, panLink, 1);
            }
            if (currentLinks != null) {
                e.setDocumentLinks(currentLinks);
            }
            if (chequeFile != null && !chequeFile.isEmpty()) {
                e.setCancelledChequeLink(saveFile(id, chequeFile, uploadDir));
            }
            if (educationalCertificates != null && !educationalCertificates.isEmpty()) {
                e.setEducationalCertificatesLink(saveFile(id, educationalCertificates, uploadDir));
            }
            if (experienceLetters != null && !experienceLetters.isEmpty()) {
                e.setExperienceLettersLink(saveFile(id, experienceLetters, uploadDir));
            }
        } catch (java.io.IOException ex) {
            throw new RuntimeException("Failed to store files", ex);
        }

        employeeMasterRepository.save(e);
        return "Documents Uploaded Successfully";
    }

    private String updateJsonArray(String currentJson, String link, int index) {
        String aadhar = "";
        String pan = "";
        if (currentJson != null && currentJson.trim().startsWith("[")) {
            try {
                String clean = currentJson.trim().substring(1, currentJson.trim().length() - 1);
                String[] parts = clean.split(",");
                if (parts.length > 0) aadhar = parts[0].replace("\"", "").trim();
                if (parts.length > 1) pan = parts[1].replace("\"", "").trim();
            } catch (Exception ex) {
                // ignore
            }
        } else if (currentJson != null && !currentJson.isBlank()) {
            String[] parts = currentJson.split(",");
            if (parts.length > 0) aadhar = parts[0].trim();
            if (parts.length > 1) pan = parts[1].trim();
        }
        
        if (index == 0) {
            aadhar = link;
        } else if (index == 1) {
            pan = link;
        }
        
        return "[\"" + aadhar + "\",\"" + pan + "\"]";
    }

    private String saveFile(Long id, org.springframework.web.multipart.MultipartFile file, java.nio.file.Path uploadDir) throws java.io.IOException {
        String fileName = id + "_" + System.currentTimeMillis() + "_" + file.getOriginalFilename();
        java.nio.file.Path filePath = uploadDir.resolve(fileName);
        file.transferTo(filePath.toAbsolutePath().toFile());
        return "/uploads/employee-docs/" + fileName;
    }

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @jakarta.annotation.PostConstruct
    public void init() {
        addColumnIfMissing("address", "TEXT");
        addColumnIfMissing("bank_account_number", "VARCHAR(255)");
        addColumnIfMissing("ifsc_code", "VARCHAR(255)");
        addColumnIfMissing("cancelled_cheque_link", "VARCHAR(255)");
        addColumnIfMissing("educational_certificates_link", "VARCHAR(255)");
        addColumnIfMissing("experience_letters_link", "VARCHAR(255)");
        addColumnIfMissing("reporting_to", "VARCHAR(255)");
        // New clean column for emergency contact (old 'emergency_contact' was JSON)
        addColumnIfMissing("emergency_contact_number", "VARCHAR(30)");

        // Add organization_id, branch_id, and role if missing
        addColumnIfMissing("organization_id", "INT");
        addColumnIfMissing("branch_id", "INT");
        addColumnIfMissing("role", "VARCHAR(100)");

        // Migrate data from old JSON emergency_contact → emergency_contact_number
        migrateEmergencyContact();

        // Update default values for existing rows
        try {
            jdbcTemplate.execute("UPDATE employee_master SET organization_id = 1 WHERE organization_id IS NULL");
            jdbcTemplate.execute("UPDATE employee_master SET branch_id = 22 WHERE branch_id IS NULL");
            jdbcTemplate.execute("UPDATE employee_master SET role = 'EMPLOYEE' WHERE role IS NULL");
        } catch (Exception ex) {
            System.err.println("Default value migration skipped: " + ex.getMessage());
        }

        // Remove redundant / duplicate columns
        dropColumnIfPresent("password_hash");
        dropColumnIfPresent("employee_name"); // duplicate of full_name
    }

    private void migrateEmergencyContact() {
        try {
            // Copy plain text values from old JSON emergency_contact into new emergency_contact_number
            jdbcTemplate.execute(
                "UPDATE employee_master SET emergency_contact_number = " +
                "CASE " +
                "  WHEN emergency_contact IS NULL THEN NULL " +
                "  WHEN JSON_VALID(emergency_contact) = 0 THEN TRIM(BOTH '\"' FROM emergency_contact) " +
                "  ELSE JSON_UNQUOTE(JSON_EXTRACT(emergency_contact, '$.phone')) " +
                "END " +
                "WHERE emergency_contact_number IS NULL AND emergency_contact IS NOT NULL"
            );
        } catch (Exception ex) {
            System.err.println("Emergency contact migration skipped: " + ex.getMessage());
        }
    }

    private void addColumnIfMissing(String column, String type) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'employee_master' AND COLUMN_NAME = ?",
                Integer.class, column);
            if (count == null || count == 0) {
                jdbcTemplate.execute("ALTER TABLE employee_master ADD COLUMN " + column + " " + type);
            }
        } catch (Exception ex) {
            System.err.println("Failed to add column " + column + ": " + ex.getMessage());
        }
    }

    private void dropColumnIfPresent(String column) {
        try {
            Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'employee_master' AND COLUMN_NAME = ?",
                Integer.class, column);
            if (count != null && count > 0) {
                jdbcTemplate.execute("ALTER TABLE employee_master DROP COLUMN " + column);
            }
        } catch (Exception ex) {
            System.err.println("Failed to drop column " + column + ": " + ex.getMessage());
        }
    }
}
