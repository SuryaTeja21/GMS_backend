package com.gms.backend.admin.branchManagement.controller;

import com.gms.backend.admin.branchManagement.dto.BranchResponseDto;
import com.gms.backend.admin.branchManagement.dto.DashboardSummaryDto;
import com.gms.backend.admin.branchManagement.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminBranchController")
@RequestMapping("/api/admin/branches")
@RequiredArgsConstructor

public class BranchController {

    private final BranchService branchService;

    @GetMapping
    public ResponseEntity<List<BranchResponseDto>> getAllBranches() {
        return ResponseEntity.ok(branchService.getAllBranches());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BranchResponseDto> getBranch(@PathVariable Long id) {
        return ResponseEntity.ok(branchService.getBranch(id));
    }

    @GetMapping("/status")
    public ResponseEntity<List<BranchResponseDto>> getByStatus(
            @RequestParam String status) {
        return ResponseEntity.ok(branchService.getBranchesByStatus(status));
    }

    @GetMapping("/search")
    public ResponseEntity<List<BranchResponseDto>> search(
            @RequestParam String keyword) {
        return ResponseEntity.ok(branchService.searchBranch(keyword));
    }

    @GetMapping("/dashboard-summary")
    public ResponseEntity<DashboardSummaryDto> dashboardSummary() {
        return ResponseEntity.ok(branchService.getDashboardSummary());
    }
}