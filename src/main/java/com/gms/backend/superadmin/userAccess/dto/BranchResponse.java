package com.gms.backend.superadmin.userAccess.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BranchResponse {
    private UUID id;
    private String branchCode;
    private String name;
    private String address;
    private String city;
    private String state;
    private Boolean isActive;
    private LocalDateTime createdAt;
}
