package com.gms.backend.superadmin.organizations.repository;

import com.gms.backend.superadmin.organizations.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import java.util.List;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    long countByOrganizationId(Long organizationId);

    void deleteByOrganizationId(Long organizationId);

    @Query("SELECT e.organizationId, COUNT(e) FROM Employee e GROUP BY e.organizationId")
    List<Object[]> countEmployeesGroupedByOrganization();
}