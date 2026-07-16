package com.gms.backend.superadmin.organizations.repository;

import com.gms.backend.superadmin.organizations.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import java.util.List;

@Repository("superadminOrganizationsBranchRepository")
public interface BranchRepository extends JpaRepository<Branch, Long> {
    java.util.Optional<Branch> findByBranchCode(String branchCode);
    long countByOrganizationId(Long organizationId);
    void deleteByOrganizationId(Long organizationId);

    @Query("SELECT b.organizationId, COUNT(b) FROM #{#entityName} b GROUP BY b.organizationId")
    List<Object[]> countBranchesGroupedByOrganization();
    
    List<Branch> findByStatus(String status);
    List<Branch> findByBranchNameContainingIgnoreCase(String branchName);
    List<Branch> findByOrganizationId(Long organizationId);
}
