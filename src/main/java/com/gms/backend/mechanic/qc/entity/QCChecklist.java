package com.gms.backend.mechanic.qc.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity(name = "MechanicQcQCChecklist")
@Table(name = "quality_check_submissions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class QCChecklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    private Long jobCardId;


    private String mechanicId;

    @Column( columnDefinition = "TEXT")
    private String checklistData;


    private String mechanicNotes;

    private String status;


    private LocalDateTime submittedAt;


    private Integer organizationId;


    private Integer branchId;


    private Integer employeeId;
}