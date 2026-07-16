package com.gms.backend.serviceadvisor.jobcard.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class JobCardRequestDto {

    private String customerId;
    private String customerName;
    private String vehicle;
    private String customerComplaints;
    private Integer odometerReading;
    private String priority;
    private String mechanicName;
    private String serviceRequirements;
    private String expectedTime;
    private String actualTime;
    private LocalDateTime startedAt;
    private LocalDateTime completedOn;
    private String assignedDate;
    private String qcStatus;
    private String branch;
}