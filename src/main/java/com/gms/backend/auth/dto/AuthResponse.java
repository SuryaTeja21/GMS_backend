package com.gms.backend.auth.dto;

import lombok.Builder;
import lombok.Data;
import java.util.Map;

@Data
@Builder
public class AuthResponse {
    private String token;
    private String role;
    private Map<String, Object> userDetails;
    
    // MFA specific
    private boolean requiresMfa;
    private String mfaSetupUrl; // Only returned if the user is setting up MFA for the first time
}
