package com.gms.backend.superadmin.approvalcenter.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalListDTO {

    private Long id;
    private String requestType;
    private Long requesterId;
    private String status;
    private Long approverId;
    private LocalDateTime createdAt;
}