package com.gms.backend.superadmin.organizations.repository;

import com.gms.backend.superadmin.organizations.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    long countByOrganizationId(Long organizationId);

}