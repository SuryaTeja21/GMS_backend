package com.gms.backend.hr.training.dto;

import lombok.Data;
import java.time.LocalDate;
import java.util.List;

@Data
public class TrainingProgramDTO {
    private String programName;
    private String trainingType;
    private String trainerName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Double cost;
    private String location;
    private List<Long> participantIds;
    private String status;
}