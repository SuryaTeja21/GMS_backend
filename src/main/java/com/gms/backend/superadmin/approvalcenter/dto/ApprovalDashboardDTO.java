package com.gms.backend.superadmin.approvalcenter.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalDashboardDTO {

    private Long pendingApprovals;
    private Long approvedToday;
    private Long rejectedCount;
    private Long totalApprovals;
}