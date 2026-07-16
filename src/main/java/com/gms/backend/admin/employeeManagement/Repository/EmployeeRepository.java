package com.gms.backend.admin.employeeManagement.Repository;
import org.springframework.stereotype.Repository;

import com.gms.backend.admin.employeeManagement.Entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@Repository("adminEmployeeRepository")
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /*
     * Search Employee By Name
     */
    List<Employee> findByEmployeeNameContainingIgnoreCase(
            String keyword);

    /*
     * Dashboard Active Employee Count
     */
    Long countByStatus(String status);

    /*
     * Filter By Status
     */
    List<Employee> findByStatus(String status);

    /*
     * Filter By Branch
     */
    List<Employee> findByBranchIgnoreCase(String branch);

    /*
     * Filter By Status And Branch
     */
    List<Employee> findByStatusAndBranchIgnoreCase(
            String status,
            String branch);

    /*
     * Email Exists Validation
     */
    boolean existsByEmail(String email);

    /*
     * Employee Code Exists Validation
     */
    boolean existsByEmployeeCode(String employeeCode);

    /*
     * Find By Employee Code
     */
    Employee findByEmployeeCode(String employeeCode);

    /*
     * Find By Email
     */
    Employee findByEmail(String email);

    /*
     * Find Active Employees
     */
    List<Employee> findByStatusIgnoreCase(String status);

    /*
     * Find Employees By Role
     */
    List<Employee> findByRoleIgnoreCase(String role);

    /*
     * Count Employees By Branch
     */
    Long countByBranch(String branch);

    /*
     * Count Employees By Role
     */
    Long countByRole(String role);
}