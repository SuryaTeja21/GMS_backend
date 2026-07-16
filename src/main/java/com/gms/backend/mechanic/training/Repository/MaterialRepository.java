package com.gms.backend.mechanic.training.Repository;

import com.gms.backend.mechanic.training.Entity.Material;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

@org.springframework.stereotype.Repository("mechanictrainingMaterialRepository")
public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByTrainingId(Long trainingId);
}