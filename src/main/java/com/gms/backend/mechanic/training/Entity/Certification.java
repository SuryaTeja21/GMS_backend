package com.gms.backend.mechanic.training.Entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity(name = "MechanicTrainingCertification")
@Table(name = "certifications")
@Data
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String code;
}