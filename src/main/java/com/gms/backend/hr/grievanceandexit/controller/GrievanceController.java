package com.gms.backend.hr.grievanceandexit.controller;

import com.gms.backend.hr.grievanceandexit.dto.*;
import com.gms.backend.hr.grievanceandexit.entity.EmployeeExit;
import com.gms.backend.hr.grievanceandexit.entity.Grievance;
import com.gms.backend.hr.grievanceandexit.service.GrievanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController("hrGrievanceandexitGrievanceController")
@RequestMapping("/api")
@RequiredArgsConstructor
public class GrievanceController {

    private final GrievanceService grievanceService;

    // ─── GRIEVANCE ────────────────────────────────────────────────

    @PostMapping("/grievances")
    public ResponseEntity<String> createGrievance(@RequestBody GrievanceRequestDto dto) {
        return ResponseEntity.ok(grievanceService.createGrievance(dto));
    }

    @GetMapping("/grievances")
    public List<Grievance> getAllGrievances() {
        return grievanceService.getAllGrievances();
    }

    @GetMapping("/grievances/employee/{empId}")
    public List<Grievance> getByEmployeeId(@PathVariable String empId) {
        return grievanceService.getByEmployeeId(empId);
    }

    @GetMapping("/grievances/dashboard")
    public Map<String, Long> getDashboardSummary() {
        return grievanceService.getDashboardSummary();
    }

    @PutMapping("/grievances/{id}/status")
    public ResponseEntity<String> updateStatus(@PathVariable Long id, @RequestBody StatusUpdateDto dto) {
        return ResponseEntity.ok(grievanceService.updateStatus(id, dto));
    }

    @GetMapping("/grievances/search")
    public List<Grievance> searchByStatus(@RequestParam String status) {
        return grievanceService.searchByStatus(status);
    }

    // ─── EXIT ─────────────────────────────────────────────────────

    @PostMapping("/exits")
    public ResponseEntity<?> createExitRequest(@RequestBody ExitRequestDto dto) {
        try {
            return ResponseEntity.ok(grievanceService.createExitRequest(dto));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/exits")
    public List<EmployeeExit> getAllExitRequests() {
        return grievanceService.getAllExitRequests();
    }

    @GetMapping("/exits/employee/{empId}")
    public List<EmployeeExit> getExitsByEmployeeId(@PathVariable String empId) {
        return grievanceService.getExitsByEmployeeId(empId);
    }

    @PostMapping("/exits/{id}/interview")
    public ResponseEntity<String> conductInterview(@PathVariable Long id, @RequestBody ExitInterviewDto dto) {
        return ResponseEntity.ok(grievanceService.conductInterview(id, dto));
    }

    @PostMapping("/exits/{id}/settlement")
    public ResponseEntity<BigDecimal> calculateSettlement(@PathVariable Long id, @RequestBody SettlementDto dto) {
        return ResponseEntity.ok(grievanceService.calculateSettlement(id, dto));
    }

    @PostMapping("/exits/{id}/generate-letter")
    public ResponseEntity<String> generateLetter(@PathVariable Long id) {
        return ResponseEntity.ok(grievanceService.generateLetter(id));
    }

    @PutMapping("/exits/{id}/relieve")
    public ResponseEntity<String> markRelieved(@PathVariable Long id) {
        return ResponseEntity.ok(grievanceService.markRelieved(id));
    }

    @PutMapping("/exits/{id}/notice-period")
    public ResponseEntity<String> updateNoticePeriod(@PathVariable Long id, @RequestParam Integer days) {
        return ResponseEntity.ok(grievanceService.updateNoticePeriod(id, days));
    }
}
