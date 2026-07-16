package com.gms.backend.superadmin.dashboard.repository;

import com.gms.backend.superadmin.dashboard.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository("superadminDashboardUserRepository")
public interface UserRepository extends JpaRepository<User, Long> {
}