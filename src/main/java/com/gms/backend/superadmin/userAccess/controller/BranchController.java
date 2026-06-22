package com.gms.backend.superadmin.userAccess.controller;

import com.gms.backend.superadmin.userAccess.dto.ApiResponse;
import com.gms.backend.superadmin.userAccess.dto.BranchResponse;
import com.gms.backend.superadmin.userAccess.service.BranchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'BRANCH_ADMIN', 'REGIONAL_MANAGER')")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getAllBranches() {
        log.info("Branch endpoint accessed successfully");
        return ResponseEntity.ok(ApiResponse.success(branchService.getAllActiveBranches()));
    }

    @GetMapping("/my-branches")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'BRANCH_ADMIN', 'REGIONAL_MANAGER', 'SERVICE_MANAGER')")
    public ResponseEntity<ApiResponse<List<BranchResponse>>> getMyBranches() {
        return ResponseEntity.ok(ApiResponse.success(branchService.getBranchesForCurrentUser()));
    }
}
