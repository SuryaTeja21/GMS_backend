package com.gms.backend.admin.branchManagement.repository;

import com.gms.backend.admin.branchManagement.entity.BranchDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BranchDocumentRepository extends JpaRepository<BranchDocument, Long> {
    List<BranchDocument> findByBranchId(Long branchId);
    long countByBranchIdAndStatus(Long branchId, String status);
}
