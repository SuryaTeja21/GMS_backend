package com.gms.backend.mechanic.progress.repository;

import com.gms.backend.mechanic.progress.entity.ProgressUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

@org.springframework.stereotype.Repository("mechanicprogressProgressUpdateRepository")
public interface ProgressUpdateRepository extends JpaRepository<ProgressUpdate, Long> {

    // EXISTING
    List<ProgressUpdate> findByJobIdOrderByCreatedAtDesc(String jobId);

    //  NEW - ACTIVE JOBS
    @Query("SELECT DISTINCT p.jobId FROM #{#entityName} p")
    List<String> findDistinctJobIds();
}