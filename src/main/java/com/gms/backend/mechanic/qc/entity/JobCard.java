package com.gms.backend.mechanic.qc.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity(name = "MechanicQcJobCard")
@Data
@Table(name = "job_cards")
@NoArgsConstructor
@AllArgsConstructor
public class JobCard {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String jobCardNumber;
    @Column(name = "vehicle_name")
    private String VehicleName;
    private String status;
}
