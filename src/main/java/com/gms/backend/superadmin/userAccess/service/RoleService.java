package com.gms.backend.superadmin.userAccess.service;

import com.gms.backend.superadmin.userAccess.dto.RoleResponse;
import com.gms.backend.superadmin.userAccess.entity.Role;
import com.gms.backend.superadmin.userAccess.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;

    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private RoleResponse mapToResponse(Role role) {
        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .slug(role.getSlug())
                .description(role.getDescription())
                .permissions(role.getPermissions())
                .isSystem(role.getIsSystem())
                .build();
    }
}
