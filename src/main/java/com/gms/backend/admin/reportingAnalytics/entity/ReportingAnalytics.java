package com.gms.backend.admin.reportingAnalytics.entity;



import jakarta.persistence.*;
        import lombok.*;

@Entity(name = "AdminReportinganalyticsReportingAnalytics")
@Table(name = "analytics")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportingAnalytics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column( nullable = false)
    private String month;


    private Double revenue;


    private String branchName;


    private Integer productivityPercentage;


    private Double growthRate;

    @Column(name = "is_best_branch")
    private Boolean bestBranch;
}