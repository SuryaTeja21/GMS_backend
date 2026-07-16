package com.gms.backend.superadmin.userAccess.dto;

import lombok.Data;

/**
 * Payload for PUT .../status endpoint.
 * Frontend sends: { "status": "Active" | "Inactive" | "Locked" }
 */
@Data
public class UserStatusDto {
    private String status;
}
