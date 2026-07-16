package com.gms.backend.serviceadvisor.jobcard.dto;

import lombok.*;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JobCardResponseDto {

    private Long id;
    private String jobCardId;
    private String customerId;
    private String customerName;
    private String vehicle;
    private String customerComplaints;
    private Integer odometerReading;
    private String priority;
    private String mechanicName;
    private String status;
    private Integer progress;
    private String serviceRequirements;
    private String expectedTime;
    private String actualTime;
    private LocalDateTime startedAt;
    private LocalDateTime completedOn;
    private String assignedDate;
    private String qcStatus;
    private LocalDateTime createdAt;
}