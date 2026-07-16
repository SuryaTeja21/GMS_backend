package com.gms.backend.hr.grievanceandexit.repository;

import com.gms.backend.hr.grievanceandexit.entity.Grievance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("hrgrievanceandexitGrievanceRepository")
public interface GrievanceRepository extends JpaRepository<Grievance, Long> {

    List<Grievance> findByStatus(String status);

    List<Grievance> findByEmployeeId(String employeeId);

    long countByStatus(String status);

    long countBySeverity(String severity);
}
