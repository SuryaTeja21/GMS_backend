package com.gms.backend.mechanic.training.Repository;

import com.gms.backend.mechanic.training.Entity.Certification;
import org.springframework.data.jpa.repository.JpaRepository;

@org.springframework.stereotype.Repository("mechanictrainingCertificationRepository")
public interface CertificationRepository extends JpaRepository<Certification, Long> {
}