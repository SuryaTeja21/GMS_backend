package com.gms.backend.superadmin.userAccess.service;

import com.gms.backend.superadmin.userAccess.dto.*;
import com.gms.backend.superadmin.userAccess.entity.*;
import com.gms.backend.superadmin.userAccess.exception.*;
import com.gms.backend.superadmin.userAccess.repository.*;
import com.gms.backend.superadmin.userAccess.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserBranchAccessRepository userBranchAccessRepository;
    private final LoginSessionRepository loginSessionRepository;
    private final AuditLogRepository auditLogRepository;
    private final BranchRepository branchRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.user.default-validity-days:90}")
    private int defaultValidityDays;

    @Value("${app.user.default-status:ACTIVE}")
    private String defaultStatus;

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new UnauthorizedException("No authenticated user found");
        }
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        return userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
    }

    private void logAudit(String action, String entityType, UUID entityId, UUID performedBy,
                          String oldValues, String newValues) {
        AuditLog auditLog = AuditLog.builder()
                .id(UUID.randomUUID())
                .action(action)
                .actionType(action)
                .entityType(entityType)
                .entityId(entityId)
                .oldValues(oldValues)
                .newValues(newValues)
                .performedAt(LocalDateTime.now())
                .build();
        auditLogRepository.save(auditLog);
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already exists: " + request.getEmail());
        }

        Role role = roleRepository.findById(request.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));

        int validityDays = request.getValidityDays() != null ? request.getValidityDays() : defaultValidityDays;
        String status = request.getStatus() != null ? request.getStatus() : defaultStatus;
        Boolean mfaEnabled = request.getMfaEnabled() != null ? request.getMfaEnabled() : false;

        UUID userId = UUID.randomUUID();
        String userCode = "USR-" + userId.toString().substring(0, 8).toUpperCase();

        User user = User.builder()
                .id(userId)
                .userCode(userCode)
                .fullName(request.getFullName())
                .email(request.getEmail().toLowerCase())
                .password(request.getPassword())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(role.getName())
                .status(status)
                .mustChangePassword(true)
                .validityDays(validityDays)
                .validityExpiresAt(LocalDateTime.now().plusDays(validityDays))
                .isLocked(false)
                .mfaEnabled(mfaEnabled)
                .loyaltyPts(0)
                .build();

        User savedUser = userRepository.save(user);

        UserRole userRole = UserRole.builder()
                .id(UUID.randomUUID())
                .userId(savedUser.getId())
                .roleId(role.getId())
                .build();
        userRoleRepository.save(userRole);

        if (request.getBranchIds() != null && !request.getBranchIds().isEmpty()) {
            List<UserBranchAccess> branchAccesses = request.getBranchIds().stream()
                    .map(branchId -> UserBranchAccess.builder()
                            .id(UUID.randomUUID())
                            .userId(savedUser.getId())
                            .branchId(branchId)
                            .build())
                    .collect(Collectors.toList());
            userBranchAccessRepository.saveAll(branchAccesses);
        }

        String newValues = String.format("{\"fullName\":\"%s\",\"email\":\"%s\",\"role\":\"%s\",\"mfaEnabled\":%b}",
                savedUser.getFullName(), savedUser.getEmail(), role.getName(), mfaEnabled);
        logAudit("USER_CREATED", "user", savedUser.getId(), getCurrentUser().getId(), null, newValues);

        log.info("User created: {} ({})", savedUser.getEmail(), savedUser.getUserCode());
        return mapToUserResponse(savedUser);
    }

    public PageResponse<UserResponse> listUsers(String search, String role, String status, Pageable pageable) {
        Page<User> userPage;

        if (search != null && !search.isBlank()) {
            userPage = userRepository.searchUsers(search, pageable);
        } else if (role != null && !role.isBlank() && status != null && !status.isBlank()) {
            userPage = userRepository.findByRoleAndStatus(role, status, pageable);
        } else if (role != null && !role.isBlank()) {
            userPage = userRepository.findByRole(role, pageable);
        } else if (status != null && !status.isBlank()) {
            userPage = userRepository.findByStatus(status, pageable);
        } else {
            userPage = userRepository.findAllActive(pageable);
        }

        List<UserResponse> content = userPage.getContent().stream()
                .map(this::mapToUserResponse)
                .collect(Collectors.toList());

        return PageResponse.<UserResponse>builder()
                .content(content)
                .pageNumber(userPage.getNumber())
                .pageSize(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .last(userPage.isLast())
                .build();
    }

    public UserResponse getUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToUserResponse(user);
    }

    @Transactional
    public UserResponse updateUser(UUID userId, UpdateUserRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        User currentUser = getCurrentUser();
        if (user.getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Cannot update your own account via this endpoint");
        }

        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(user.getEmail())) {
            if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
                throw new ConflictException("Email already exists: " + request.getEmail());
            }
        }

        String oldRoleName = user.getRole();
        String oldValues = String.format("{\"fullName\":\"%s\",\"email\":\"%s\",\"role\":\"%s\",\"status\":\"%s\"}",
                user.getFullName(), user.getEmail(), oldRoleName, user.getStatus());

        if (request.getFullName() != null) user.setFullName(request.getFullName());
        if (request.getEmail() != null) user.setEmail(request.getEmail().toLowerCase());
        if (request.getStatus() != null) user.setStatus(request.getStatus());

        if (request.getValidityDays() != null) {
            user.setValidityDays(request.getValidityDays());
            user.setValidityExpiresAt(LocalDateTime.now().plusDays(request.getValidityDays()));
        }

        if (request.getRoleId() != null) {
            Role newRole = roleRepository.findById(request.getRoleId())
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
            user.setRole(newRole.getName());

            userRoleRepository.deleteByUserId(user.getId());
            UserRole userRole = UserRole.builder()
                    .id(UUID.randomUUID())
                    .userId(user.getId())
                    .roleId(newRole.getId())
                    .build();
            userRoleRepository.save(userRole);
        }

        if (request.getBranchIds() != null) {
            userBranchAccessRepository.deleteByUserId(user.getId());
            if (!request.getBranchIds().isEmpty()) {
                List<UserBranchAccess> branchAccesses = request.getBranchIds().stream()
                        .map(branchId -> UserBranchAccess.builder()
                                .id(UUID.randomUUID())
                                .userId(user.getId())
                                .branchId(branchId)
                                .build())
                        .collect(Collectors.toList());
                userBranchAccessRepository.saveAll(branchAccesses);
            }
        }

        User updatedUser = userRepository.save(user);

        String newValues = String.format("{\"fullName\":\"%s\",\"email\":\"%s\",\"role\":\"%s\",\"status\":\"%s\"}",
                updatedUser.getFullName(), updatedUser.getEmail(), updatedUser.getRole(), updatedUser.getStatus());

        logAudit("USER_UPDATED", "user", updatedUser.getId(), currentUser.getId(), oldValues, newValues);
        return mapToUserResponse(updatedUser);
    }

    @Transactional
    public void deleteUser(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getId().equals(getCurrentUser().getId())) {
            throw new ForbiddenException("Cannot delete your own account");
        }

        user.setDeletedAt(LocalDateTime.now());
        userRepository.save(user);

        loginSessionRepository.invalidateUserSessions(user.getId());

        String oldValues = String.format("{\"email\":\"%s\",\"status\":\"%s\"}",
                user.getEmail(), user.getStatus());
        logAudit("USER_DELETED", "user", user.getId(), getCurrentUser().getId(), oldValues, null);
    }

    @Transactional
    public void lockAccount(UUID userId, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (user.getId().equals(getCurrentUser().getId())) {
            throw new ForbiddenException("Cannot lock your own account");
        }

        user.setIsLocked(true);
        user.setLockReason(reason);
        user.setLockedAt(LocalDateTime.now());
        user.setLockedBy(getCurrentUser().getId().toString().replace("-", "").getBytes(java.nio.charset.StandardCharsets.UTF_8));
        userRepository.save(user);

        loginSessionRepository.invalidateUserSessions(user.getId());

        String oldValues = "{\"isLocked\":false}";
        String newValues = String.format("{\"isLocked\":true,\"reason\":\"%s\"}", reason);
        logAudit("ACCOUNT_LOCKED", "user", user.getId(), getCurrentUser().getId(), oldValues, newValues);
    }

    @Transactional
    public void unlockAccount(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setIsLocked(false);
        user.setLockReason(null);
        user.setLockedAt(null);
        user.setLockedBy(null);
        userRepository.save(user);

        logAudit("ACCOUNT_UNLOCKED", "user", user.getId(), getCurrentUser().getId(),
                "{\"isLocked\":true}", "{\"isLocked\":false}");
    }

    @Transactional
    public void resetPassword(UUID userId, ResetPasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        user.setPasswordHash(passwordEncoder.encode(request.getTemporaryPassword()));
        user.setMustChangePassword(request.getMustChange() != null ? request.getMustChange() : true);
        userRepository.save(user);

        logAudit("PASSWORD_RESET", "user", user.getId(), getCurrentUser().getId(),
                null, "{\"mustChangePassword\":true}");
    }

    private UserResponse mapToUserResponse(User user) {
        List<UserBranchAccess> branchAccesses = userBranchAccessRepository.findByUserId(user.getId());

        List<String> branchCodes = branchAccesses.stream()
                .map(uba -> branchRepository.findById(uba.getBranchId())
                        .map(Branch::getBranchCode)
                        .orElse(null))
                .filter(code -> code != null)
                .collect(Collectors.toList());

        List<String> branchNames = branchAccesses.stream()
                .map(uba -> branchRepository.findById(uba.getBranchId())
                        .map(Branch::getName)
                        .orElse(null))
                .filter(name -> name != null)
                .collect(Collectors.toList());

        return UserResponse.builder()
                .id(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .userCode(user.getUserCode())
                .status(user.getStatus())
                .role(user.getRole())
                .validityDays(user.getValidityDays())
                .validityExpiresAt(user.getValidityExpiresAt())
                .isLocked(user.getIsLocked())
                .lockReason(user.getLockReason())
                .mfaEnabled(user.getMfaEnabled())
                .branchCodes(branchCodes)
                .branchNames(branchNames)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
