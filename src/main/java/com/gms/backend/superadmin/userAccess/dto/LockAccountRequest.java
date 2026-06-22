package com.gms.backend.superadmin.userAccess.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LockAccountRequest {

    @NotBlank(message = "Lock reason is required")
    private String reason;
}
