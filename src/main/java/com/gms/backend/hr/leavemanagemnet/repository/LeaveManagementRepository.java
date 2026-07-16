package com.gms.backend.hr.leavemanagemnet.repository;

import com.gms.backend.hr.leavemanagemnet.entity.LeaveRequest;
import com.gms.backend.hr.leavemanagemnet.enums.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("hrleavemanagemnetLeaveManagementRepository")
public interface LeaveManagementRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByStatus(LeaveStatus status);

    List<LeaveRequest> findByEmployeeId(Long employeeId);

    long countByStatus(LeaveStatus status);
}