package com.gms.backend.superadmin.branches.dto;

import lombok.Data;

/**
 * Payload for PATCH/PUT .../status endpoint.
 * Frontend sends: { "status": "Active" }
 */
@Data
public class BranchStatusDto {
    private String status;
}
