package com.gms.backend.serviceadvisor.dashboard.entity;

import com.gms.backend.serviceadvisor.dashboard.enums.JobCardStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "ServiceadvisorDashboardJobCard")
@Table(name = "job_cards")
@Getter
@Setter
public class JobCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column( nullable = false, unique = true)
    private String jobCardNumber;

    @Enumerated(EnumType.STRING)

    private JobCardStatus status;


    private LocalDate deliveryDate;


    @Column(name = "completed_on")
    private LocalDateTime completedOn;


    private LocalDateTime createdOn;
}
