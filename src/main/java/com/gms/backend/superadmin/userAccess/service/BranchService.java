package com.gms.backend.superadmin.userAccess.service;

import com.gms.backend.superadmin.userAccess.dto.BranchResponse;
import com.gms.backend.superadmin.userAccess.entity.Branch;
import com.gms.backend.superadmin.userAccess.entity.User;
import com.gms.backend.superadmin.userAccess.entity.UserBranchAccess;
import com.gms.backend.superadmin.userAccess.exception.UnauthorizedException;
import com.gms.backend.superadmin.userAccess.repository.BranchRepository;
import com.gms.backend.superadmin.userAccess.repository.UserBranchAccessRepository;
import com.gms.backend.superadmin.userAccess.repository.UserRepository;
import com.gms.backend.superadmin.userAccess.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository branchRepository;
    private final UserRepository userRepository;
    private final UserBranchAccessRepository userBranchAccessRepository;

    public List<BranchResponse> getAllActiveBranches() {
        return branchRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<BranchResponse> getBranchesForCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new UnauthorizedException("No authenticated user found");
        }
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        User user = userRepository.findById(userDetails.getId())
                .orElseThrow(() -> new UnauthorizedException("User not found"));

        if ("Super Admin".equalsIgnoreCase(user.getRole())) {
            return getAllActiveBranches();
        }

        List<UserBranchAccess> accesses = userBranchAccessRepository.findByUserId(user.getId());

        return accesses.stream()
                .map(uba -> branchRepository.findById(uba.getBranchId()).orElse(null))
                .filter(branch -> branch != null)
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BranchResponse mapToResponse(Branch branch) {
        return BranchResponse.builder()
                .id(branch.getId())
                .branchCode(branch.getBranchCode())
                .name(branch.getName())
                .address(branch.getAddress())
                .city(branch.getCity())
                .state(branch.getState())
                .isActive(branch.getIsActive())
                .createdAt(branch.getCreatedAt())
                .build();
    }
}
