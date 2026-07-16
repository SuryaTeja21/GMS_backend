package com.gms.backend.mechanic.training.Repository;

import com.gms.backend.mechanic.training.Entity.UserTraining;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@org.springframework.stereotype.Repository("mechanictrainingUserTrainingRepository")
public interface UserTrainingRepository extends JpaRepository<UserTraining, Long> {

    List<UserTraining> findByUserId(Long userId);

    long countByUserIdAndStatus(Long userId, String status);
}