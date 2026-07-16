package com.gms.backend.mechanic.training.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity(name = "MechanicTrainingUserTraining")
@Table(name = "trainings")
@Data
public class UserTraining {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long trainingId;

    private String status;
    private Integer progress;

    private LocalDate dueDate;
    private LocalDate completionDate;
}