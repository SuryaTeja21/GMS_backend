package com.gms.backend.hr.grievanceandexit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "HrGrievanceandexitEmployeeExit")
@Table(name = "employee_exits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeExit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String employeeId;

    private String employeeName;

    private String role;

    private String reason;

    private Integer noticePeriod;

    private LocalDate lastWorkingDate;

    private String exitStatus;

    private String interviewStatus;

    private String settlementStatus;

    private String letterStatus;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
