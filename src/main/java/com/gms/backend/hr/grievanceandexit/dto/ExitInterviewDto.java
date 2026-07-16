package com.gms.backend.hr.grievanceandexit.dto;

import lombok.Data;

@Data
public class ExitInterviewDto {
    private String feedback;
    private Boolean rehireEligible;
    private Integer rating;
    private Boolean wouldRecommend;
    private String mainReason;
}
