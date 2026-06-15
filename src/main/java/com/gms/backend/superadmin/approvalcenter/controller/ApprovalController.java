package com.gms.backend.superadmin.approvalcenter.controller;

import com.gms.backend.superadmin.approvalcenter.dto.*;
import com.gms.backend.superadmin.approvalcenter.entity.Approval;
import com.gms.backend.superadmin.approvalcenter.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService service;

    @GetMapping
    public ResponseEntity<List<Approval>> getAll(
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "priority", required = false) String priority) {

        return ResponseEntity.ok(service.getApprovals(type, priority));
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
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(service.reject(id));
    }
}