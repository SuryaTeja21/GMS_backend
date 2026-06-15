package com.gms.backend.superadmin.approvalcenter.service;

import com.gms.backend.superadmin.approvalcenter.dto.*;
import com.gms.backend.superadmin.approvalcenter.entity.Approval;
import com.gms.backend.superadmin.approvalcenter.enums.*;
import com.gms.backend.superadmin.approvalcenter.repository.ApprovalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    private final ApprovalRepository repo;

    @Override
    public List<Approval> getApprovals(String type, String priority) {

        List<Approval> list = repo.findAll();
        List<ApprovalListDTO> listDTO = new ArrayList<>();

        return list.stream()
                .filter(a -> type == null || a.getRequestType().equalsIgnoreCase(type))
                .filter(a -> priority == null || a.getPriority().equalsIgnoreCase(priority))
                .toList();
    }

    @Override
    public Approval getApprovalById(Long id) {

        return repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Approval not found"));
    }

    @Override
    public ApprovalDetailsDTO approve(Long id) {

        Approval a = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Approval not found"));

        a.setStatus(String.valueOf(ApprovalStatus.APPROVED));

        repo.save(a);
        return toDetailsDTO(a);
    }

    @Override
    public ApprovalDetailsDTO reject(Long id) {

        Approval a = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Approval not found"));

        a.setStatus(String.valueOf(ApprovalStatus.REJECTED));

        repo.save(a);
        return toDetailsDTO(a);
    }

    private ApprovalDetailsDTO toDetailsDTO(Approval a) {
        return ApprovalDetailsDTO.builder()
                .id(a.getId())
                .requestType(a.getRequestType())
                .organizationId(a.getOrganizationId())
                .requesterId(a.getRequesterId())
                .payload(a.getPayload())
                .status(a.getStatus())
                .comments(a.getComments())
                .approverId(a.getApproverId())
                .priority(a.getPriority())
                .branch(a.getBranch())
                .createdAt(a.getCreatedAt())
                .build();
    }
}