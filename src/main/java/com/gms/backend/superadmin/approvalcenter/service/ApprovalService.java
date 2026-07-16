package com.gms.backend.superadmin.approvalcenter.service;

import com.gms.backend.superadmin.approvalcenter.dto.*;
import com.gms.backend.superadmin.approvalcenter.entity.Approval;

import java.util.List;

public interface ApprovalService {

    List<Approval> getApprovals(String type, String priority);

    List<Approval> getResolvedApprovals(String type, String priority);

    Approval getApprovalById(Long id);

    ApprovalDetailsDTO approve(Long id);

    ApprovalDetailsDTO reject(Long id, String reason);
}