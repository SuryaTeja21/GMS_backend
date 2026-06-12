package com.gms.backend.admin.branchManagement.repository;

import com.gms.backend.admin.branchManagement.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BranchRepository extends JpaRepository<Branch, UUID> {

    List<Branch> findByStatus(String status);

    List<Branch> findByBranchNameContainingIgnoreCase(String branchName);
}