package com.gms.backend.mechanic.training.Repository;

import com.gms.backend.mechanic.training.Entity.UserCertification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@org.springframework.stereotype.Repository("mechanictrainingUserCertificationRepository")
public interface UserCertificationRepository extends JpaRepository<UserCertification, Long> {

    // Get all certifications for a user
    List<UserCertification> findByUserId(Long userId);

    // Count total certifications for dashboard
    long countByUserId(Long userId);
}