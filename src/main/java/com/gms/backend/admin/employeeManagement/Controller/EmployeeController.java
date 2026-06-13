package com.gms.backend.admin.employeeManagement.Controller;

import com.gms.backend.admin.employeeManagement.Dto.DashboardDto;
import com.gms.backend.admin.employeeManagement.Entity.Employee;
import com.gms.backend.admin.employeeManagement.Service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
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
    public ResponseEntity<Page<Employee>> getEmployees(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(required = false)
            String status,

            @RequestParam(required = false)
            String branch,

            @RequestParam(required = false)
            String search) {

        return ResponseEntity.ok(
                employeeService.getEmployees(
                        page,
                        size,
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
     * 4. Add Employee
     */
    @PostMapping
    public ResponseEntity<?> addEmployee(
            @RequestBody Employee employee) {

        employeeService.save(employee);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Employee Created Successfully"
                )
        );
    }

    /*
     * 5. Update Employee
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateEmployee(
            @PathVariable Long id,
            @RequestBody Employee employee) {

        employeeService.update(id, employee);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Employee Updated Successfully"
                )
        );
    }

    /*
     * 6. Delete Employee
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteEmployee(
            @PathVariable Long id) {

        employeeService.delete(id);

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Employee Deleted Successfully"
                )
        );
    }

    /*
     * 7. Change Employee Status
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        employeeService.updateStatus(
                id,
                request.get("status")
        );

        return ResponseEntity.ok(
                Map.of(
                        "message",
                        "Employee Status Updated Successfully"
                )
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