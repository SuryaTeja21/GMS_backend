package com.gms.backend.admin.employeeManagement.Controller;

import com.gms.backend.admin.employeeManagement.Dto.DashboardDto;
import com.gms.backend.admin.employeeManagement.Entity.Employee;
import com.gms.backend.admin.employeeManagement.Service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController("adminEmployeeController")
@RequestMapping("/api/admin/employees")

public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /*
     * 1. Dashboard Summary API
     */
    @GetMapping("/dashboard")
    public ResponseEntity<DashboardDto> getDashboard() {

        return ResponseEntity.ok(
                employeeService.dashboard()
        );
    }

    /*
     * 2. Employee List API
     */
    @GetMapping
    public ResponseEntity<List<Employee>> getEmployees(
            @RequestParam(required = false)
            String status,

            @RequestParam(required = false)
            String branch,

            @RequestParam(required = false)
            String search) {

        return ResponseEntity.ok(
                employeeService.getEmployees(
                        status,
                        branch,
                        search
                )
        );
    }

    /*
     * 3. Get Employee By I'd
     */
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                employeeService.getById(id)
        );
    }


    /*
     * 8. Search Employee
     */
    @GetMapping("/search")
    public ResponseEntity<List<Employee>> searchEmployee(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                employeeService.search(keyword)
        );
    }

    /*
     * 9. Filter Employee
     */
    @GetMapping("/filter")
    public ResponseEntity<List<Employee>> filterEmployee(

            @RequestParam(required = false)
            String status,

            @RequestParam(required = false)
            String branch) {

        return ResponseEntity.ok(
                employeeService.filter(
                        status,
                        branch
                )
        );
    }

    /*
     * 10. Export Employees
     */
    @GetMapping("/export")
    public ResponseEntity<?> exportEmployees() {

        return ResponseEntity.ok(
                Map.of(
                        "fileName",
                        "employees.xlsx",
                        "message",
                        "Export Success"
                )
        );
    }

    /*
     * 11. Productivity API
     */
    @GetMapping("/productivity")
    public ResponseEntity<?> getProductivity() {

        return ResponseEntity.ok(
                employeeService.getProductivity()
        );
    }
}
