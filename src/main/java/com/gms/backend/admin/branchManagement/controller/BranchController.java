package com.gms.backend.admin.branchManagement.controller;

import com.gms.backend.admin.branchManagement.dto.BranchRequestDto;
import com.gms.backend.admin.branchManagement.dto.BranchResponseDto;
import com.gms.backend.admin.branchManagement.dto.DashboardSummaryDto;
import com.gms.backend.admin.branchManagement.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/branches")
@RequiredArgsConstructor
@CrossOrigin("*")
public class BranchController {

    private final BranchService branchService;

    @GetMapping
    public ResponseEntity<List<BranchResponseDto>> getAllBranches() {

        return ResponseEntity.ok(
                branchService.getAllBranches());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BranchResponseDto> getBranch(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                branchService.getBranch(id));
    }

    @PostMapping
    public ResponseEntity<BranchResponseDto> createBranch(
            @RequestBody BranchRequestDto request) {

        return ResponseEntity.ok(
                branchService.createBranch(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BranchResponseDto> updateBranch(
            @PathVariable UUID id,
            @RequestBody BranchRequestDto request) {

        return ResponseEntity.ok(
                branchService.updateBranch(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBranch(
            @PathVariable UUID id) {

        branchService.deleteBranch(id);

        return ResponseEntity.ok(
                "Branch deleted successfully");
    }

    @GetMapping("/status")
    public ResponseEntity<List<BranchResponseDto>> getByStatus(
            @RequestParam String status) {

        return ResponseEntity.ok(
                branchService.getBranchesByStatus(status));
    }

    @GetMapping("/search")
    public ResponseEntity<List<BranchResponseDto>> search(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                branchService.searchBranch(keyword));
    }

    @GetMapping("/dashboard-summary")
    public ResponseEntity<DashboardSummaryDto> dashboardSummary() {

        return ResponseEntity.ok(
                branchService.getDashboardSummary());
    }
}