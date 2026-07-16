package com.gms.backend.hr.performance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity(name = "HrPerformancePerformanceReview")
@Table(name = "performance_reviews")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reviewId;

    @Column(name = "employee_id")
    private Long employeeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", referencedColumnName = "id", insertable = false, updatable = false)
    private com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity employee;

    @Column(name = "cycle_id")
    private Long cycleId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_id", referencedColumnName = "cycle_id", insertable = false, updatable = false)
    private AppraisalCycle appraisalCycle;

    @Column(name = "reviewer_id")
    private Long reviewerId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id", referencedColumnName = "id", insertable = false, updatable = false)
    private com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity reviewerEmployee;

    private String employeeName;

    private String employeeCode;

    private String cycle;

    private String reviewer;

    private LocalDate reviewDate;

    private Double overallScore;

    @Column(name = "automated_score")
    private Double automatedScore;

    @Column(name = "hr_override_score")
    private Double hrOverrideScore;

    private String status;

    @Column(columnDefinition = "TEXT")
    private String comments;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}