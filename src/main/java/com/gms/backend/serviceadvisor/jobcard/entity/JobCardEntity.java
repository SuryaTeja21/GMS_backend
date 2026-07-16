package com.gms.backend.serviceadvisor.jobcard.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity(name = "ServiceadvisorJobcardJobCardEntity")
@Table(name = "job_cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobCardEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String jobCardId;

    @Column(length = 50)
    private String customerId;

    private String customerName;

    @Column(name = "vehicle_details")
    private String vehicle;


    @Column(columnDefinition = "TEXT")
    private String customerComplaints;

    private Integer odometerReading;

    private String priority;

    private String mechanicName;

    private String status;
    private Integer progress;

    @Column(name = "service_requirements", columnDefinition = "TEXT")
    private String serviceRequirements;

    @Column(name = "expected_time")
    private String expectedTime;

    @Column(name = "actual_time")
    private String actualTime;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_on")
    private LocalDateTime completedOn;

    @Column(name = "assigned_date")
    private String assignedDate;

    @Column(name = "qc_status")
    private String qcStatus;

    private LocalDateTime createdAt;

    @PrePersist
    public void setCreatedAt() {
        this.createdAt = LocalDateTime.now();
    }
}