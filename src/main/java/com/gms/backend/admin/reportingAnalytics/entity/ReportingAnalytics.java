package com.gms.backend.admin.reportingAnalytics.entity;



import jakarta.persistence.*;
        import lombok.*;

@Entity
@Table(name = "reporting_analytics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportingAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "month", nullable = false)
    private String month;

    @Column(name = "revenue")
    private Double revenue;

    @Column(name = "branch_name")
    private String branchName;

    @Column(name = "productivity_percentage")
    private Integer productivityPercentage;

    @Column(name = "growth_rate")
    private Double growthRate;

    @Column(name = "is_best_branch")
    private Boolean bestBranch;
}