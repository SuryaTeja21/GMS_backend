package com.gms.backend.hr.employeemaster.repository;

import com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("hrEmployeemasterEmployeeMasterRepository")
public interface EmployeeMasterRepository
        extends JpaRepository<EmployeeMasterEntity, Long> {

}
