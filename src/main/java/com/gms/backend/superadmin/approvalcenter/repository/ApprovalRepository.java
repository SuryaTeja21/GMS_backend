package com.gms.backend.superadmin.approvalcenter.repository;

import com.gms.backend.superadmin.approvalcenter.entity.Approval;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository("superadminApprovalcenterApprovalRepository")
public interface ApprovalRepository extends JpaRepository<Approval, Long> {
    List<Approval> findByStatus(String status);
    List<Approval> findByStatusNot(String status);
}