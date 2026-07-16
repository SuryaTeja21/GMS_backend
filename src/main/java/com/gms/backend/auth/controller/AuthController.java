package com.gms.backend.auth.controller;

import com.gms.backend.auth.dto.AuthResponse;
import com.gms.backend.auth.dto.LoginRequest;
import com.gms.backend.auth.dto.VerifyMfaRequest;
import com.gms.backend.auth.security.JwtTokenProvider;
import com.gms.backend.superadmin.userAccess.repository.UserJdbcRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.jboss.aerogear.security.otp.Totp;
import org.jboss.aerogear.security.otp.api.Base32;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.gms.backend.superadmin.auditlogs.service.AuditLogServiceImpl;
import com.gms.backend.superadmin.auditlogs.dto.AuditLogRequestDto;
import jakarta.servlet.http.HttpServletRequest;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserJdbcRepository userRepository;
    private final JwtTokenProvider tokenProvider;
    private final AuditLogServiceImpl auditLogService;

    public static final String APP_NAME = "GMS";

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        Map<String, Object> user = userRepository.findByNameOrEmail(request.getUsername());

        if (user == null) {
            logLoginEvent(request.getUsername(), "Failed - User Not Found", httpRequest, null);
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        // For now, doing a plain text check since the seeder uses plain text in the repo (or bcrypt in real scenarios).
        // Since we don't have PasswordEncoder set up globally yet, checking password_hash directly:
        String storedPassword = (String) user.get("password_hash");
        System.out.println("Login attempt: " + request.getUsername() + ", provided pass: " + request.getPassword() + ", stored pass: " + storedPassword);
        if (!storedPassword.equals(request.getPassword())) {
            logLoginEvent(request.getUsername(), "Failed - Invalid Password", httpRequest, null);
            return ResponseEntity.status(401).body("Invalid username or password");
        }

        boolean mfaEnabled = false; // Forced to false to isolate MFA for testing
        /*
        Object mfaObj = user.get("mfa_enabled");
        if (mfaObj != null) {
            if (mfaObj instanceof Boolean) {
                mfaEnabled = (Boolean) mfaObj;
            } else if (mfaObj instanceof Integer) {
                mfaEnabled = (Integer) mfaObj == 1;
            }
        }
        */

        Long userId = ((Number) user.get("id")).longValue();
        String role = (String) user.get("role");

        if (mfaEnabled) {
            String totpSecret = (String) user.get("totp_secret");
            String mfaSetupUrl = null;

            // First time MFA setup for this user
            if (totpSecret == null || totpSecret.isEmpty()) {
                totpSecret = Base32.random();
                userRepository.updateTotpSecret(userId, totpSecret);
                mfaSetupUrl = String.format("otpauth://totp/%s:%s?secret=%s&issuer=%s",
                        APP_NAME,
                        URLEncoder.encode((String) user.get("email"), StandardCharsets.UTF_8),
                        totpSecret,
                        APP_NAME);
            }

            String mfaToken = tokenProvider.generateMfaToken(request.getUsername());

            return ResponseEntity.ok(AuthResponse.builder()
                    .requiresMfa(true)
                    .token(mfaToken)
                    .mfaSetupUrl(mfaSetupUrl)
                    .build());
        }

        // MFA not enabled, issue full token
        userRepository.updateLastLogin(userId);
        String token = tokenProvider.generateToken(request.getUsername(), role);
        
        logLoginEvent(request.getUsername(), "Success", httpRequest, userId);

        return ResponseEntity.ok(AuthResponse.builder()
                .token(token)
                .role(role)
                .userDetails(sanitizeUser(user))
                .requiresMfa(false)
                .build());
    }

    @PostMapping("/verify-mfa")
    public ResponseEntity<?> verifyMfa(@Valid @RequestBody VerifyMfaRequest request, HttpServletRequest httpRequest) {
        // The token here is the temporary MFA token
        if (!tokenProvider.validateToken(request.getToken()) || !tokenProvider.isMfaPendingToken(request.getToken())) {
            logLoginEvent("Unknown (MFA)", "Failed - Invalid MFA Token", httpRequest, null);
            return ResponseEntity.status(401).body("Invalid or expired MFA token");
        }

        String username = tokenProvider.getUsernameFromJWT(request.getToken());
        Map<String, Object> user = userRepository.findByNameOrEmail(username);

        if (user == null) {
            return ResponseEntity.status(404).body("User not found");
        }

        String totpSecret = (String) user.get("totp_secret");
        if (totpSecret == null || totpSecret.isEmpty()) {
            return ResponseEntity.status(400).body("MFA is not set up for this user");
        }

        Totp totp = new Totp(totpSecret);
        try {
            if (!totp.verify(request.getCode())) {
                logLoginEvent(username, "Failed - Incorrect MFA Code", httpRequest, null);
                return ResponseEntity.status(401).body("Invalid MFA code");
            }
        } catch (Exception e) {
            logLoginEvent(username, "Failed - Incorrect MFA Code", httpRequest, null);
            return ResponseEntity.status(401).body("Invalid MFA code");
        }

        // Code is valid, issue full JWT
        String role = (String) user.get("role");
        Long userId = ((Number) user.get("id")).longValue();
        userRepository.updateLastLogin(userId);
        String token = tokenProvider.generateToken(username, role);

        logLoginEvent(username, "Success (MFA)", httpRequest, userId);

        return ResponseEntity.ok(AuthResponse.builder()
                .token(token)
                .role(role)
                .userDetails(sanitizeUser(user))
                .requiresMfa(false)
                .build());
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest httpRequest) {
        String authHeader = httpRequest.getHeader("Authorization");
        String username = "Unknown";
        Long userId = null;
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            try {
                if (tokenProvider.validateToken(token)) {
                    username = tokenProvider.getUsernameFromJWT(token);
                    Map<String, Object> user = userRepository.findByNameOrEmail(username);
                    if (user != null) {
                        userId = ((Number) user.get("id")).longValue();
                    }
                }
            } catch (Exception e) {
                // Ignore token errors on logout
            }
        }
        
        logLoginEvent(username, "Logged Out", httpRequest, userId);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    private void logLoginEvent(String username, String status, HttpServletRequest request, Long entityId) {
        try {
            AuditLogRequestDto dto = new AuditLogRequestDto();
            dto.setAction("LOGIN");
            dto.setActionType("LOGIN");
            dto.setResourceType("AUTH");
            dto.setEntityName("AUTH");
            dto.setEntityId(entityId);
            dto.setPerformedBy(username);
            dto.setIpAddress(request.getRemoteAddr());
            dto.setResult(status.startsWith("Success") ? "Success" : "Failed");
            dto.setDescription("User login attempt: " + status);
            dto.setDeviceInfo(request.getHeader("User-Agent"));
            
            auditLogService.createAuditLog(dto);
        } catch (Exception e) {
            System.err.println("Failed to log login event: " + e.getMessage());
        }
    }

    private Map<String, Object> sanitizeUser(Map<String, Object> user) {
        Map<String, Object> safeUser = new HashMap<>(user);
        safeUser.remove("password_hash");
        safeUser.remove("totp_secret");
        return safeUser;
    }
}
