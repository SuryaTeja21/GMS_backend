package com.gms.backend.superadmin.approvalcenter.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalDetailsDTO {

    private Long id;
    private String requestType;
    private Long organizationId;
    private Long requesterId;
    private String payload;
    private String status;
    private Long approverId;
    private String comments;
    private LocalDateTime createdAt;
    private String priority;
    private String branch;
}