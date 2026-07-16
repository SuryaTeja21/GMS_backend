package com.gms.backend.hr.grievanceandexit.repository;

import com.gms.backend.hr.grievanceandexit.entity.ExitInterview;
import org.springframework.data.jpa.repository.JpaRepository;

@org.springframework.stereotype.Repository("hrgrievanceandexitExitInterviewRepository")
public interface ExitInterviewRepository extends JpaRepository<ExitInterview, Long> {

}
