package com.gms.backend.superadmin.branches.repository;

import com.gms.backend.superadmin.branches.entity.BranchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BranchRepository
        extends JpaRepository<BranchEntity, Long> {
}
