package com.gms.backend.mechanic.training.Entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity(name = "MechanicTrainingUserCertification")
@Table(name = "certifications")
@Data
public class UserCertification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long certificationId;

    private LocalDate issueDate;
    private LocalDate expiryDate;
}