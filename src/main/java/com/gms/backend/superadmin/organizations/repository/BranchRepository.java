package com.gms.backend.superadmin.organizations.repository;

import com.gms.backend.superadmin.organizations.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Query;
import java.util.List;

@Repository
public interface BranchRepository extends JpaRepository<Branch, Long> {
    long countByOrganizationId(Long organizationId);
    void deleteByOrganizationId(Long organizationId);

    @Query("SELECT b.organizationId, COUNT(b) FROM Branch b GROUP BY b.organizationId")
    List<Object[]> countBranchesGroupedByOrganization();
}
