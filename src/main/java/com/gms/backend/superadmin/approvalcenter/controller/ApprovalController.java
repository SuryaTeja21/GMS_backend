package com.gms.backend.superadmin.approvalcenter.controller;

import com.gms.backend.superadmin.approvalcenter.dto.*;
import com.gms.backend.superadmin.approvalcenter.entity.Approval;
import com.gms.backend.superadmin.approvalcenter.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("superadminApprovalcenterApprovalController")
@RequestMapping("/api/super-admin/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService service;

    @GetMapping("/pending")
    public ResponseEntity<?> getPending(
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "priority", required = false) String priority) {
        try {
            List<Approval> list = service.getApprovals(type, priority);
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            // Return an empty list gracefully in case the database table is not initialized yet
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
    }

    @GetMapping("/resolved")
    public ResponseEntity<?> getResolved(
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "priority", required = false) String priority) {
        try {
            List<Approval> list = service.getResolvedApprovals(type, priority);
            return ResponseEntity.ok(list);
        } catch (Exception e) {
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Approval> getById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.getApprovalById(id));
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<ApprovalDetailsDTO> approve(
            @PathVariable("id") Long id) {
        return ResponseEntity.ok(service.approve(id));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ApprovalDetailsDTO> reject(
            @PathVariable("id") Long id,
            @RequestBody(required = false) ApprovalActionDTO action) {

        String reason = "";
        if (action != null) {
            reason = action.getReason() != null ? action.getReason() : action.getComments();
        }
        return ResponseEntity.ok(service.reject(id, reason));
    }
}