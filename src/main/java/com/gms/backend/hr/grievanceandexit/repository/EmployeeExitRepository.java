package com.gms.backend.hr.grievanceandexit.repository;

import com.gms.backend.hr.grievanceandexit.entity.EmployeeExit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("hrgrievanceandexitEmployeeExitRepository")
public interface EmployeeExitRepository extends JpaRepository<EmployeeExit, Long> {

    List<EmployeeExit> findByEmployeeId(String employeeId);

    Optional<EmployeeExit> findFirstByEmployeeIdAndExitStatusNot(String employeeId, String status);

    boolean existsByEmployeeIdAndExitStatusNot(String employeeId, String status);
}
