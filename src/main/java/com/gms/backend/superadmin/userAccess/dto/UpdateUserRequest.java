package com.gms.backend.superadmin.userAccess.dto;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateUserRequest {
    private String fullName;
    private String email;

    @Pattern(regexp = "ACTIVE|INACTIVE|PENDING", message = "Status must be ACTIVE, INACTIVE, or PENDING")
    private String status;

    private Integer validityDays;
    private UUID roleId;
    private List<UUID> branchIds;
}
