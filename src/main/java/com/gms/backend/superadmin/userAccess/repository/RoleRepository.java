package com.gms.backend.superadmin.userAccess.repository;

import com.gms.backend.superadmin.userAccess.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {
    Optional<Role> findBySlug(String slug);
    Optional<Role> findByName(String name);
}
