package com.gms.backend.superadmin.userAccess.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private UUID id;
    private String fullName;
    private String email;
    private String userCode;
    private String status;
    private String role;
    private Integer validityDays;
    private LocalDateTime validityExpiresAt;
    private Boolean isLocked;
    private String lockReason;
    private Boolean mfaEnabled;
    private List<String> branchCodes;
    private List<String> branchNames;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}