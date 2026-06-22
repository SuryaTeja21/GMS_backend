package com.gms.backend.superadmin.userAccess.controller;

import com.gms.backend.superadmin.userAccess.dto.ApiResponse;
import com.gms.backend.superadmin.userAccess.dto.DashboardStatsResponse;
import com.gms.backend.superadmin.userAccess.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/user-stats")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'BRANCH_ADMIN')")
    public ResponseEntity<ApiResponse<DashboardStatsResponse>> getUserStats() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getUserStats()));
    }
}
