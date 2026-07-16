package com.gms.backend.hr.leavemanagemnet.service;

import com.gms.backend.hr.leavemanagemnet.dto.LeaveResponseDto;
import com.gms.backend.hr.leavemanagemnet.entity.LeaveRequest;
import com.gms.backend.hr.leavemanagemnet.enums.LeaveStatus;
import com.gms.backend.hr.leavemanagemnet.repository.LeaveManagementRepository;
import com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity;
import com.gms.backend.hr.employeemaster.repository.EmployeeMasterRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("hrLeavemanagemnetLeaveManagementService")
@SuppressWarnings("all")
public class LeaveManagementService {

    private final LeaveManagementRepository repository;
    private final EmployeeMasterRepository employeeMasterRepository;

    public LeaveManagementService(
            LeaveManagementRepository repository,
            EmployeeMasterRepository employeeMasterRepository
    ) {
        this.repository = repository;
        this.employeeMasterRepository = employeeMasterRepository;
    }

    // Get All Leaves
    public List<LeaveResponseDto> getLeaves(
            String status
    ) {
        List<LeaveRequest> leaveRequests;

        if (status == null || status.equalsIgnoreCase("ALL")) {
            leaveRequests = repository.findAll();
        } else {
            leaveRequests = repository.findByStatus(
                    LeaveStatus.valueOf(
                            status.toUpperCase()
                    )
            );
        }

        return leaveRequests.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // Get Employee Leaves
    public List<LeaveResponseDto> getEmployeeLeaves(
            Long employeeId
    ) {
        List<LeaveRequest> leaveRequests = repository.findByEmployeeId(employeeId);
        return leaveRequests.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // Apply Leave
    public LeaveRequest applyLeave(
            LeaveRequest request
    ) {
        if (request.getEmployeeId() == null) {
            throw new RuntimeException("Employee ID is required");
        }

        EmployeeMasterEntity emp = employeeMasterRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        request.setBranchId(emp.getBranchId() != null ? emp.getBranchId().intValue() : 1);
        request.setOrganizationId(emp.getOrganizationId() != null ? emp.getOrganizationId().intValue() : 1);
        request.setStatus(LeaveStatus.PENDING);
        request.setCreatedAt(LocalDateTime.now());

        if (request.getDays() == null && request.getFromDate() != null && request.getToDate() != null) {
            long daysBetween = ChronoUnit.DAYS.between(request.getFromDate(), request.getToDate()) + 1;
            request.setDays((int) daysBetween);
        }

        return repository.save(request);
    }

    // Dashboard Stats
    public Map<String, Long> getStats() {
        Map<String, Long> stats = new HashMap<>();

        stats.put(
                "pending",
                repository.countByStatus(
                        LeaveStatus.PENDING
                )
        );

        stats.put(
                "approved",
                repository.countByStatus(
                        LeaveStatus.APPROVED
                )
        );

        stats.put(
                "rejected",
                repository.countByStatus(
                        LeaveStatus.REJECTED
                )
        );

        stats.put(
                "totalRequests",
                repository.count()
        );

        return stats;
    }

    // Approve Leave
    public String approveLeave(
            Long id
    ) {
        LeaveRequest leave = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Leave Request Not Found"
                        ));

        leave.setStatus(
                LeaveStatus.APPROVED
        );

        leave.setApprovalDate(
                LocalDate.now()
        );

        repository.save(leave);

        return "Leave Approved Successfully";
    }

    // Reject Leave
    public String rejectLeave(
            Long id
    ) {
        LeaveRequest leave = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Leave Request Not Found"
                        ));

        leave.setStatus(
                LeaveStatus.REJECTED
        );

        leave.setApprovalDate(
                LocalDate.now()
        );

        repository.save(leave);

        return "Leave Rejected Successfully";
    }

    // DTO Mapping
    private LeaveResponseDto mapToDto(
            LeaveRequest leave
    ) {
        String empName = leave.getEmployee() != null ? leave.getEmployee().getFullName() : null;
        String empCode = leave.getEmployee() != null ? leave.getEmployee().getUserCode() : null;

        return new LeaveResponseDto(
                leave.getId(),
                leave.getEmployeeId(),
                leave.getLeaveType(),
                leave.getFromDate(),
                leave.getToDate(),
                leave.getDays(),
                leave.getReason(),
                leave.getStatus(),
                empName,
                empCode
        );
    }
}
