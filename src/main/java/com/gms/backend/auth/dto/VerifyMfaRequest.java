package com.gms.backend.auth.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class VerifyMfaRequest {
    @NotBlank
    private String token; // The temporary MFA token
    
    @NotBlank
    private String code; // The 6-digit TOTP code
}
