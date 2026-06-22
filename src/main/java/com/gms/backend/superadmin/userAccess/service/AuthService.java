package com.gms.backend.superadmin.userAccess.service;

import com.gms.backend.superadmin.userAccess.dto.AuthResponse;
import com.gms.backend.superadmin.userAccess.dto.ChangePasswordRequest;
import com.gms.backend.superadmin.userAccess.dto.LoginRequest;
import com.gms.backend.superadmin.userAccess.entity.LoginSession;
import com.gms.backend.superadmin.userAccess.entity.User;
import com.gms.backend.superadmin.userAccess.exception.*;
import com.gms.backend.superadmin.userAccess.repository.LoginSessionRepository;
import com.gms.backend.superadmin.userAccess.repository.UserRepository;
import com.gms.backend.superadmin.userAccess.security.CustomUserDetails;
import com.gms.backend.superadmin.userAccess.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final LoginSessionRepository loginSessionRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.jwt.access-token-expiry-minutes:15}")
    private int accessTokenExpiryMinutes;

    @Value("${app.jwt.refresh-token-expiry-days:7}")
    private int refreshTokenExpiryDays;

    @Transactional
    public AuthResponse login(LoginRequest request, String ipAddress, String userAgent) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail().toLowerCase(),
                            request.getPassword()
                    )
            );

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

            User user = userRepository.findById(userDetails.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            log.info("User loaded: {}, role: {}", user.getEmail(), user.getRole());

            if (user.getValidityExpiresAt() != null &&
                    user.getValidityExpiresAt().isBefore(LocalDateTime.now())) {
                throw new AccountExpiredException("Account validity has expired");
            }

            if (Boolean.TRUE.equals(user.getIsLocked())) {
                throw new AccountLockedException("Account is locked: " + user.getLockReason());
            }

            if (user.getDeletedAt() != null) {
                throw new UnauthorizedException("Account has been deactivated");
            }

            if (!"ACTIVE".equalsIgnoreCase(user.getStatus())) {
                throw new UnauthorizedException("Account is not active");
            }


            userRepository.save(user);

            String accessToken = jwtUtil.generateAccessToken(user);
            String refreshToken = jwtUtil.generateRefreshToken(user);

            LoginSession session = LoginSession.builder()
                    .id(UUID.randomUUID())
                    .userId(user.getId())
                    .sessionToken(refreshToken)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .isActive(true)
                    .expiresAt(LocalDateTime.now().plusDays(refreshTokenExpiryDays))
                    .lastActiveAt(LocalDateTime.now())
                    .build();
            loginSessionRepository.save(session);

            if (Boolean.TRUE.equals(user.getMustChangePassword())) {
                return AuthResponse.builder()
                        .mustChangePassword(true)
                        .tempAccessToken(accessToken)
                        .message("Password change required")
                        .build();
            }

            return AuthResponse.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken)
                    .expiresIn(accessTokenExpiryMinutes * 60L)
                    .mustChangePassword(false)
                    .message("Login successful")
                    .user(AuthResponse.UserInfo.builder()
                            .id(user.getId())
                            .fullName(user.getFullName())
                            .email(user.getEmail())
                            .role(user.getRole())
                            .build())
                    .build();

        } catch (BadCredentialsException e) {
            throw new UnauthorizedException("Invalid email or password");
        }
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new ValidationException("Old password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(false);
        userRepository.save(user);

        loginSessionRepository.invalidateUserSessions(user.getId());
    }

    @Transactional
    public void logout(String token) {
        String email = jwtUtil.getEmailFromToken(token);
        userRepository.findByEmail(email.toLowerCase()).ifPresent(user -> {
            loginSessionRepository.invalidateUserSessions(user.getId());
        });
    }
}
