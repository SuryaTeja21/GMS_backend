package com.gms.backend.superadmin.userAccess.controller;

import com.gms.backend.superadmin.userAccess.dto.ApiResponse;
import com.gms.backend.superadmin.userAccess.dto.AuthResponse;
import com.gms.backend.superadmin.userAccess.dto.ChangePasswordRequest;
import com.gms.backend.superadmin.userAccess.dto.LoginRequest;
import com.gms.backend.superadmin.userAccess.entity.LoginSession;
import com.gms.backend.superadmin.userAccess.entity.User;
import com.gms.backend.superadmin.userAccess.exception.ResourceNotFoundException;
import com.gms.backend.superadmin.userAccess.exception.UnauthorizedException;
import com.gms.backend.superadmin.userAccess.repository.LoginSessionRepository;
import com.gms.backend.superadmin.userAccess.repository.UserRepository;
import com.gms.backend.superadmin.userAccess.security.JwtUtil;
import com.gms.backend.superadmin.userAccess.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final LoginSessionRepository loginSessionRepository;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request,
                                                           HttpServletRequest httpRequest) {
        String ipAddress = getClientIp(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        return ResponseEntity.ok(ApiResponse.success(authService.login(request, ipAddress, userAgent)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(@RequestHeader("X-Refresh-Token") String refreshToken) {
        if (!jwtUtil.isTokenValid(refreshToken)) {
            throw new UnauthorizedException("Invalid or expired refresh token");
        }

        LoginSession session = loginSessionRepository.findBySessionToken(refreshToken)
                .orElseThrow(() -> new UnauthorizedException("Refresh token not found"));

        if (Boolean.FALSE.equals(session.getIsActive()) ||
                (session.getExpiresAt() != null && session.getExpiresAt().isBefore(LocalDateTime.now()))) {
            throw new UnauthorizedException("Refresh token has been revoked or expired");
        }

        UUID userId = jwtUtil.getUserIdFromToken(refreshToken);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        String newAccessToken = jwtUtil.generateAccessToken(user);
        String newRefreshToken = jwtUtil.generateRefreshToken(user);

        session.setIsActive(false);
        loginSessionRepository.save(session);

        LoginSession newSession = LoginSession.builder()
                .id(UUID.randomUUID())
                .userId(session.getUserId())
                .sessionToken(newRefreshToken)
                .ipAddress(session.getIpAddress())
                .userAgent(session.getUserAgent())
                .isActive(true)
                .expiresAt(LocalDateTime.now().plusDays(7))
                .lastActiveAt(LocalDateTime.now())
                .build();
        loginSessionRepository.save(newSession);

        return ResponseEntity.ok(ApiResponse.success(
                AuthResponse.builder()
                        .accessToken(newAccessToken)
                        .refreshToken(newRefreshToken)
                        .expiresIn(jwtUtil.getAccessTokenExpirySeconds())
                        .message("Token refreshed successfully")
                        .build()));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @RequestHeader("Authorization") String authHeader,
            @Valid @RequestBody ChangePasswordRequest request) {
        String token = extractToken(authHeader);
        String email = jwtUtil.getEmailFromToken(token);
        authService.changePassword(email, request);
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Authorization") String authHeader) {
        String token = extractToken(authHeader);
        authService.logout(token);
        return ResponseEntity.ok(ApiResponse.success(null, "Logged out successfully"));
    }

    private String extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new UnauthorizedException("Invalid authorization header");
        }
        return authHeader.substring(7);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwarded = request.getHeader("X-Forwarded-For");
        if (xForwarded != null && !xForwarded.isEmpty()) {
            return xForwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
