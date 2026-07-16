package com.gms.backend.mechanic.training.Repository;

import com.gms.backend.mechanic.training.Entity.Training;
import org.springframework.data.jpa.repository.JpaRepository;

@org.springframework.stereotype.Repository("mechanictrainingTrainingRepository")
public interface TrainingRepository extends JpaRepository<Training, Long> {
}