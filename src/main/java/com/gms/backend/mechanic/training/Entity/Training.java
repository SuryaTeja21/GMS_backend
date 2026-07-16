package com.gms.backend.mechanic.training.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity(name = "MechanicTrainingTraining")
@Table(name = "trainings")
@Data
public class Training {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String code;
}