package com.gms.backend.hr.grievanceandexit.service;

import com.gms.backend.hr.grievanceandexit.dto.*;
import com.gms.backend.hr.grievanceandexit.entity.EmployeeExit;
import com.gms.backend.hr.grievanceandexit.entity.ExitInterview;
import com.gms.backend.hr.grievanceandexit.entity.FinalSettlement;
import com.gms.backend.hr.grievanceandexit.entity.Grievance;
import com.gms.backend.hr.grievanceandexit.repository.EmployeeExitRepository;
import com.gms.backend.hr.grievanceandexit.repository.ExitInterviewRepository;
import com.gms.backend.hr.grievanceandexit.repository.FinalSettlementRepository;
import com.gms.backend.hr.grievanceandexit.repository.GrievanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("hrGrievanceandexitGrievanceServiceImpl")
@RequiredArgsConstructor
@SuppressWarnings("all")
public class GrievanceServiceImpl implements GrievanceService {

    private final GrievanceRepository grievanceRepository;
    private final EmployeeExitRepository employeeExitRepository;
    private final ExitInterviewRepository exitInterviewRepository;
    private final FinalSettlementRepository finalSettlementRepository;
    private final JdbcTemplate jdbcTemplate;

    // ─── GRIEVANCE ────────────────────────────────────────────────

    @Override
    public String createGrievance(GrievanceRequestDto dto) {
        Grievance grievance = Grievance.builder()
                .grievanceCode("GRV/2026/" + System.currentTimeMillis())
                .employeeId(dto.getEmployeeId())
                .employeeName(dto.getEmployeeName())
                .role(dto.getRole())
                .category(dto.getCategory())
                .severity(dto.getSeverity())
                .description(dto.getDescription())
                .status("Pending")
                .slaDays(7)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        grievanceRepository.save(grievance);
        return "Grievance created successfully";
    }

    @Override
    public List<Grievance> getAllGrievances() {
        return grievanceRepository.findAll();
    }

    @Override
    public List<Grievance> getByEmployeeId(String employeeId) {
        return grievanceRepository.findByEmployeeId(employeeId);
    }

    @Override
    public Map<String, Long> getDashboardSummary() {
        Map<String, Long> dashboard = new HashMap<>();
        dashboard.put("total", grievanceRepository.count());
        dashboard.put("pending", grievanceRepository.countByStatus("Pending"));
        dashboard.put("underReview", grievanceRepository.countByStatus("Under Review"));
        dashboard.put("resolved", grievanceRepository.countByStatus("Resolved"));
        dashboard.put("highSeverity", grievanceRepository.countBySeverity("High"));
        return dashboard;
    }

    @Override
    public String updateStatus(Long id, StatusUpdateDto dto) {
        Grievance grievance = grievanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Grievance not found"));
        grievance.setStatus(dto.getStatus());
        grievance.setRemarks(dto.getRemarks());
        if (dto.getResolutionNote() != null) {
            grievance.setResolutionNote(dto.getResolutionNote());
        }
        grievance.setUpdatedAt(LocalDateTime.now());
        grievanceRepository.save(grievance);
        return "Status updated successfully";
    }

    @Override
    public List<Grievance> searchByStatus(String status) {
        return grievanceRepository.findByStatus(status);
    }

    // ─── EXIT ─────────────────────────────────────────────────────

    @Override
    public String createExitRequest(ExitRequestDto dto) {
        // Block duplicate active exits
        boolean hasActiveExit = employeeExitRepository
                .existsByEmployeeIdAndExitStatusNot(dto.getEmployeeId(), "Relieved");
        if (hasActiveExit) {
            throw new RuntimeException("Employee already has an active exit request in progress.");
        }

        EmployeeExit exit = EmployeeExit.builder()
                .employeeId(dto.getEmployeeId())
                .employeeName(dto.getEmployeeName())
                .role(dto.getRole())
                .reason(dto.getReason())
                .noticePeriod(dto.getNoticePeriod() != null ? dto.getNoticePeriod() : 30)
                .lastWorkingDate(dto.getLastWorkingDate())
                .exitStatus("Pending HR Review")
                .interviewStatus("Pending")
                .settlementStatus("Pending")
                .letterStatus("Not Generated")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        employeeExitRepository.save(exit);
        return "Exit request submitted successfully";
    }

    @Override
    public List<EmployeeExit> getAllExitRequests() {
        return employeeExitRepository.findAll();
    }

    @Override
    public List<EmployeeExit> getExitsByEmployeeId(String employeeId) {
        return employeeExitRepository.findByEmployeeId(employeeId);
    }

    @Override
    public String conductInterview(Long id, ExitInterviewDto dto) {
        EmployeeExit exit = employeeExitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exit not found"));

        ExitInterview interview = ExitInterview.builder()
                .exitId(id)
                .feedback(dto.getFeedback())
                .rehireEligible(dto.getRehireEligible())
                .rating(dto.getRating())
                .wouldRecommend(dto.getWouldRecommend())
                .mainReason(dto.getMainReason())
                .build();
        exitInterviewRepository.save(interview);

        exit.setInterviewStatus("Completed");
        exit.setExitStatus("Interview Done");
        exit.setUpdatedAt(LocalDateTime.now());
        employeeExitRepository.save(exit);

        return "Exit interview submitted successfully";
    }

    @Override
    public BigDecimal calculateSettlement(Long id, SettlementDto dto) {
        EmployeeExit exit = employeeExitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exit not found"));

        BigDecimal noticePay = dto.getNoticePeriodPay() != null ? dto.getNoticePeriodPay() : BigDecimal.ZERO;
        BigDecimal leaveEnc = dto.getLeaveEncashment() != null ? dto.getLeaveEncashment() : BigDecimal.ZERO;

        BigDecimal finalAmount = dto.getSalary()
                .add(dto.getBonus())
                .add(noticePay)
                .add(leaveEnc)
                .subtract(dto.getDeductions());

        FinalSettlement settlement = FinalSettlement.builder()
                .exitId(id)
                .salary(dto.getSalary())
                .bonus(dto.getBonus())
                .noticePeriodPay(noticePay)
                .leaveEncashment(leaveEnc)
                .deductions(dto.getDeductions())
                .finalAmount(finalAmount)
                .build();
        finalSettlementRepository.save(settlement);

        exit.setSettlementStatus("Completed");
        exit.setExitStatus("Settlement Done");
        exit.setUpdatedAt(LocalDateTime.now());
        employeeExitRepository.save(exit);

        return finalAmount;
    }

    @Override
    public String generateLetter(Long id) {
        EmployeeExit exit = employeeExitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exit not found"));
        exit.setLetterStatus("Generated");
        exit.setExitStatus("Letter Generated");
        exit.setUpdatedAt(LocalDateTime.now());
        employeeExitRepository.save(exit);
        return "Relieving letter generated successfully";
    }

    @Override
    public String markRelieved(Long id) {
        EmployeeExit exit = employeeExitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exit not found"));
                
        if (exit.getEmployeeId() != null && !exit.getEmployeeId().trim().isEmpty()) {
            try {
                jdbcTemplate.update("UPDATE employee_master SET status = 'Inactive' WHERE user_code = ?", exit.getEmployeeId());
                List<String> emails = jdbcTemplate.queryForList("SELECT email FROM employee_master WHERE user_code = ?", String.class, exit.getEmployeeId());
                if (!emails.isEmpty() && emails.get(0) != null) {
                    String email = emails.get(0);
                    jdbcTemplate.update("UPDATE authentication SET status = 'Inactive', is_locked = 1, lock_reason = 'Relieved' WHERE email = ?", email);
                    jdbcTemplate.update("UPDATE user_access SET status = 'Inactive', is_locked = 1, lock_reason = 'Relieved' WHERE email = ?", email);
                }
            } catch (Exception e) {
                // Ignore DB errors during deactivation to ensure the exit process can complete
            }
        }
        
        exit.setExitStatus("Relieved");
        exit.setUpdatedAt(LocalDateTime.now());
        employeeExitRepository.save(exit);
        return "Employee marked as relieved";
    }

    @Override
    public String updateNoticePeriod(Long id, Integer noticePeriod) {
        EmployeeExit exit = employeeExitRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Exit not found"));
        exit.setNoticePeriod(noticePeriod);
        exit.setUpdatedAt(LocalDateTime.now());
        employeeExitRepository.save(exit);
        return "Notice period updated";
    }
}
