package com.gms.backend.superadmin.approvalcenter.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalActionDTO {

    private String comments;
    private String reason;
}