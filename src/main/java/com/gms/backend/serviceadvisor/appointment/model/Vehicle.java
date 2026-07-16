package com.gms.backend.serviceadvisor.appointment.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity(name = "ServiceadvisorAppointmentVehicle")
@Table(name = "vehicles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "reg_no")
    private String regNo;

    private String brand;

    private String model;

    private String vehicleType;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;
}