package com.gms.backend.superadmin.dashboard.repository;

import com.gms.backend.superadmin.dashboard.entity.LiveOperation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LiveOperationRepository extends JpaRepository<LiveOperation, Long> {
}