package com.gms.backend.hr.training.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "HrTrainingProgram")
@Table(name = "hr_training_programs")
@Data
public class TrainingProgram {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title")
    private String programName;

    @Column(name = "type")
    private String trainingType;

    @Column(name = "trainer")
    private String trainerName;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    private Double cost;

    private String location;

    @Column(name = "participants", columnDefinition = "json")
    private String participantsJson;

    private String status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}