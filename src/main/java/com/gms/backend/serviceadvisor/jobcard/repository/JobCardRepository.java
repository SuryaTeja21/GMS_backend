package com.gms.backend.serviceadvisor.jobcard.repository;

import com.gms.backend.serviceadvisor.jobcard.entity.JobCardEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

@org.springframework.stereotype.Repository("serviceadvisorjobcardJobCardRepository")
public interface JobCardRepository extends JpaRepository<JobCardEntity, Long> {
    Optional<JobCardEntity> findTopByOrderByIdDesc();
    List<JobCardEntity> findByMechanicName(String mechanicName);
}