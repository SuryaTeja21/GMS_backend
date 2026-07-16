package com.gms.backend.superadmin.organizations.repository;

import com.gms.backend.superadmin.organizations.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository("superadminOrganizationsEmployeeRepository")
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query(value = "SELECT COUNT(*) FROM employee_master WHERE organization_id = ?1", nativeQuery = true)
    long countByOrganizationId(Long organizationId);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM employee_master WHERE organization_id = ?1", nativeQuery = true)
    void deleteByOrganizationId(Long organizationId);

    @Query(value = "SELECT organization_id, COUNT(*) FROM employee_master GROUP BY organization_id", nativeQuery = true)
    List<Object[]> countEmployeesGroupedByOrganization();
}