package com.gms.backend.admin.reportingAnalytics.dto;



import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BranchProductivityResponse {

    private String branchName;
    private Integer productivityPercentage;
}
