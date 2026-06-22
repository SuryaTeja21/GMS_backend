package com.gms.backend.superadmin.userAccess.repository;

import com.gms.backend.superadmin.userAccess.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BranchRepository extends JpaRepository<Branch, UUID> {
    List<Branch> findByIsActiveTrue();
    Optional<Branch> findByBranchCode(String branchCode);
}
