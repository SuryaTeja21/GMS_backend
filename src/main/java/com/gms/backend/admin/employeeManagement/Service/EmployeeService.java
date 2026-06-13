package com.gms.backend.admin.employeeManagement.Service;

import com.gms.backend.admin.employeeManagement.Dto.DashboardDto;
import com.gms.backend.admin.employeeManagement.Entity.Employee;
import com.gms.backend.admin.employeeManagement.Repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    /*
     * Dashboard API
     */
    public DashboardDto dashboard() {

        Long totalEmployees = employeeRepository.count();

        Long activeEmployees =
                employeeRepository.countByStatus("ACTIVE");

        Double avgProductivity =
                employeeRepository.findAll()
                        .stream()
                        .map(Employee::getProductivity)
                        .filter(Objects::nonNull)
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElse(0.0);

        return new DashboardDto(
                totalEmployees,
                activeEmployees,
                avgProductivity
        );
    }

    /*
     * Employee List API
     */
    public Page<Employee> getEmployees(
            int page,
            int size,
            String status,
            String branch,
            String search) {

        Pageable pageable =
                PageRequest.of(
                        page,
                        size,
                        Sort.by("employeeId").descending()
                );

        List<Employee> employees =
                employeeRepository.findAll();

        if (status != null && !status.isEmpty()) {
            employees = employees.stream()
                    .filter(emp ->
                            status.equalsIgnoreCase(emp.getStatus()))
                    .collect(Collectors.toList());
        }

        if (branch != null && !branch.isEmpty()) {
            employees = employees.stream()
                    .filter(emp ->
                            branch.equalsIgnoreCase(emp.getBranch()))
                    .collect(Collectors.toList());
        }

        if (search != null && !search.isEmpty()) {
            employees = employees.stream()
                    .filter(emp ->
                            emp.getEmployeeName()
                                    .toLowerCase()
                                    .contains(search.toLowerCase()))
                    .collect(Collectors.toList());
        }

        int start = (int) pageable.getOffset();

        if (start > employees.size()) {
            return new PageImpl<>(
                    new ArrayList<>(),
                    pageable,
                    employees.size()
            );
        }

        int end =
                Math.min(
                        start + pageable.getPageSize(),
                        employees.size()
                );

        List<Employee> pageContent =
                employees.subList(start, end);

        return new PageImpl<>(
                pageContent,
                pageable,
                employees.size()
        );
    }

    /*
     * Get Employee By Id
     */
    public Employee getById(Long id) {

        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Employee Not Found"
                        ));
    }

    /*
     * Add Employee
     */
    public Employee save(Employee employee) {

        if (employeeRepository.existsByEmail(
                employee.getEmail())) {

            throw new RuntimeException(
                    "Email Already Exists");
        }

        if (employeeRepository.existsByEmployeeCode(
                employee.getEmployeeCode())) {

            throw new RuntimeException(
                    "Employee Code Already Exists");
        }

        return employeeRepository.save(employee);
    }

    /*
     * Update Employee
     */
    public Employee update(
            Long id,
            Employee employee) {

        Employee existing =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Employee Not Found"
                                ));

        existing.setEmployeeCode(
                employee.getEmployeeCode());

        existing.setEmployeeName(
                employee.getEmployeeName());

        existing.setRole(
                employee.getRole());

        existing.setBranch(
                employee.getBranch());

        existing.setEmail(
                employee.getEmail());

        existing.setMobile(
                employee.getMobile());

        existing.setJoiningDate(
                employee.getJoiningDate());

        existing.setProductivity(
                employee.getProductivity());

        existing.setStatus(
                employee.getStatus());

        return employeeRepository.save(existing);
    }

    /*
     * Delete Employee
     */
    public void delete(Long id) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Employee Not Found"
                                ));

        employeeRepository.delete(employee);
    }

    /*
     * Change Employee Status
     */
    public void updateStatus(
            Long id,
            String status) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Employee Not Found"
                                ));

        employee.setStatus(status);

        employeeRepository.save(employee);
    }

    /*
     * Search Employee
     */
    public List<Employee> search(
            String keyword) {

        return employeeRepository
                .findByEmployeeNameContainingIgnoreCase(
                        keyword
                );
    }

    /*
     * Filter Employee
     */
    public List<Employee> filter(
            String status,
            String branch) {

        if (status != null &&
                branch != null &&
                !status.isEmpty() &&
                !branch.isEmpty()) {

            return employeeRepository
                    .findByStatusAndBranchIgnoreCase(
                            status,
                            branch
                    );
        }

        if (status != null &&
                !status.isEmpty()) {

            return employeeRepository
                    .findByStatus(status);
        }

        if (branch != null &&
                !branch.isEmpty()) {

            return employeeRepository
                    .findByBranchIgnoreCase(branch);
        }

        return employeeRepository.findAll();
    }

    /*
     * Productivity API
     */
    public List<Map<String, Object>> getProductivity() {

        List<Employee> employees =
                employeeRepository.findAll();

        List<Map<String, Object>> response =
                new ArrayList<>();

        for (Employee employee : employees) {

            Map<String, Object> map =
                    new HashMap<>();

            map.put(
                    "employeeId",
                    employee.getEmployeeId());

            map.put(
                    "employeeName",
                    employee.getEmployeeName());

            map.put(
                    "productivity",
                    employee.getProductivity());

            response.add(map);
        }

        return response;
    }
}