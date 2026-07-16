package com.gms.backend.serviceadvisor.dashboard.entity;

import com.gms.backend.serviceadvisor.dashboard.enums.EstimationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity(name = "ServiceadvisorDashboardEstimation")
@Table(name = "estimations")
@Getter
@Setter
public class Estimation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column( nullable = false, unique = true)
    private String estimationNumber;

    @Column( nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)

    private EstimationStatus status;


    private LocalDate createdDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private Customer customer;
}
