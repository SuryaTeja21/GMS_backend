package com.gms.backend.superadmin.branches.controller;

import com.gms.backend.superadmin.branches.dto.BranchRequestDto;
import com.gms.backend.superadmin.branches.dto.BranchStatusDto;
import com.gms.backend.superadmin.branches.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * BranchController – thin REST controller; all logic is in BranchService.
 *
 * Endpoints (matching frontend branches.js):
 *   GET    /api/super-admin/branches
 *   GET    /api/super-admin/branches/{branchId}
 *   POST   /api/super-admin/branches
 *   PUT    /api/super-admin/branches/{branchId}
 *   PUT    /api/super-admin/branches/{branchId}/status
 */
@RestController("superadminBranchesBranchController")
@RequestMapping("/api/super-admin")
@RequiredArgsConstructor

public class BranchController {

    private final BranchService branchService;

    // ── GET ALL ──────────────────────────────────────────────────────────
    @GetMapping("/branches")
    public ResponseEntity<?> getBranches(
            @RequestParam(required = false) Long organizationId) {
        try {
            return ResponseEntity.ok(branchService.getBranches(organizationId));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ── GET BY ID ────────────────────────────────────────────────────────
    @GetMapping("/branches/{branchId}")
    public ResponseEntity<?> getBranchById(@PathVariable Long branchId) {
        try {
            Map<String, Object> branch = branchService.getBranchById(branchId);
            if (branch == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Branch not found"));
            }
            return ResponseEntity.ok(branch);
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ── CREATE ───────────────────────────────────────────────────────────
    @PostMapping("/branches")
    public ResponseEntity<?> createBranch(@RequestBody BranchRequestDto dto) {
        try {
            branchService.createBranch(dto);
            return ResponseEntity.ok(Map.of("message", "Branch created successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ── UPDATE (partial) ─────────────────────────────────────────────────
    @PutMapping("/branches/{branchId}")
    public ResponseEntity<?> updateBranch(
            @PathVariable Long branchId,
            @RequestBody Map<String, Object> body) {
        try {
            branchService.updateBranch(branchId, body);
            return ResponseEntity.ok(Map.of("message", "Branch updated successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    // ── STATUS CHANGE ────────────────────────────────────────────────────
    @PutMapping("/branches/{branchId}/status")
    public ResponseEntity<?> changeBranchStatus(
            @PathVariable Long branchId,
            @RequestBody BranchStatusDto dto) {
        try {
            branchService.changeBranchStatus(branchId, dto.getStatus());
            return ResponseEntity.ok(Map.of("message", "Branch status updated to " + dto.getStatus()));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}
