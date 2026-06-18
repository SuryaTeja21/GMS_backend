package com.gms.backend.superadmin.organizations.controller;

import com.gms.backend.superadmin.organizations.entity.Branch;
import com.gms.backend.superadmin.organizations.entity.Employee;
import com.gms.backend.superadmin.organizations.repository.BranchRepository;
import com.gms.backend.superadmin.organizations.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@CrossOrigin("*")
public class SuperAdminMockController {

    private final BranchRepository branchRepository;
    private final EmployeeRepository employeeRepository;

    // 1. Get Branches
    @GetMapping("/api/super-admin/branches")
    public ResponseEntity<List<Map<String, Object>>> getBranches() {
        List<Branch> branches = branchRepository.findAll();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Branch b : branches) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", b.getBranchId());
            map.put("orgId", b.getOrganizationId());
            map.put("code", b.getBranchCode());
            map.put("name", b.getBranchName());
            map.put("status", b.getStatus() != null ? b.getStatus() : "Active");
            response.add(map);
        }
        return ResponseEntity.ok(response);
    }

    // 2. Get Users (Employees)
    @GetMapping("/api/super-admin/users")
    public ResponseEntity<List<Map<String, Object>>> getUsers() {
        List<Employee> employees = employeeRepository.findAll();
        List<Map<String, Object>> response = new ArrayList<>();
        for (Employee emp : employees) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", emp.getEmployeeId());
            map.put("employeeCode", "EMP-" + emp.getEmployeeId());
            map.put("name", emp.getEmployeeName());
            map.put("fullName", emp.getEmployeeName());
            map.put("role", emp.getDesignation() != null ? emp.getDesignation() : "Employee");
            map.put("status", emp.getStatus() != null ? emp.getStatus() : "Active");
            map.put("branchId", emp.getBranchId());
            response.add(map);
        }
        return ResponseEntity.ok(response);
    }

    // 3. Get Pending Approvals
    @GetMapping("/api/super-admin/approvals/pending")
    public ResponseEntity<List<Object>> getPendingApprovals() {
        return ResponseEntity.ok(Collections.emptyList());
    }

    // 4. Config General
    @GetMapping("/api/v1/config/general")
    public ResponseEntity<Map<String, Object>> getGeneralConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("systemName", "GarageOS by Mantha Tech");
        config.put("supportEmail", "support@garageos.com");
        config.put("timeZone", "IST");
        config.put("dateFormat", "DD/MM/YYYY");
        config.put("dataRetention", 7);
        return ResponseEntity.ok(config);
    }

    @PutMapping("/api/v1/config/general")
    public ResponseEntity<String> updateGeneralConfig(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok("General Configuration Updated Successfully");
    }

    // 5. Config Security
    @GetMapping("/api/v1/config/security")
    public ResponseEntity<Map<String, Object>> getSecurityConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("sessionTimeout", 30);
        config.put("maxSessions", 2);
        config.put("failedLoginAttempts", 5);
        config.put("passwordExpiry", 90);
        config.put("minPasswordLength", 8);
        return ResponseEntity.ok(config);
    }

    @PutMapping("/api/v1/config/security")
    public ResponseEntity<String> updateSecurityConfig(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok("Security Configuration Updated Successfully");
    }

    // 6. Config Backup
    @GetMapping("/api/v1/config/backup")
    public ResponseEntity<Map<String, Object>> getBackupConfig() {
        Map<String, Object> config = new HashMap<>();
        config.put("backupFrequency", "daily");
        config.put("backupTime", "02:00");
        config.put("backupRetentionPeriod", 30);
        return ResponseEntity.ok(config);
    }

    @PutMapping("/api/v1/config/backup")
    public ResponseEntity<String> updateBackupConfig(@RequestBody Map<String, Object> body) {
        return ResponseEntity.ok("Backup Configuration Updated Successfully");
    }

    // 7. Config Workflows
    @GetMapping("/api/v1/config/workflows")
    public ResponseEntity<List<Map<String, Object>>> getWorkflows() {
        List<Map<String, Object>> list = new ArrayList<>();
        
        Map<String, Object> w1 = new HashMap<>();
        w1.put("id", 1);
        w1.put("name", "Capital Expense (>₹50K)");
        w1.put("hierarchy", List.of("Inventory Manager", "Admin", "Super Admin"));
        list.add(w1);

        Map<String, Object> w2 = new HashMap<>();
        w2.put("id", 2);
        w2.put("name", "Discount Approval (>15%)");
        w2.put("hierarchy", List.of("Service Advisor", "Admin", "Super Admin"));
        list.add(w2);

        Map<String, Object> w3 = new HashMap<>();
        w3.put("id", 3);
        w3.put("name", "New Hire");
        w3.put("hierarchy", List.of("HR Manager", "Admin", "Super Admin"));
        list.add(w3);

        Map<String, Object> w4 = new HashMap<>();
        w4.put("id", 4);
        w4.put("name", "Pricing Adjustments (>10%)");
        w4.put("hierarchy", List.of("Admin", "Super Admin"));
        list.add(w4);
        
        return ResponseEntity.ok(list);
    }
}
