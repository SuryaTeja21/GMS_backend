package com.gms.backend.mechanic.qc.repository;


import com.gms.backend.mechanic.qc.entity.JobCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@org.springframework.stereotype.Repository("mechanicqcJobCardRepository")
public interface JobCardRepository extends JpaRepository<JobCard, Long> {

    List<JobCard> findByStatus(String status);

    long countByStatus(String status);
}
