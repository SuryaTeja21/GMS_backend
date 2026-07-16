package com.gms.backend.mechanic.performance.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PerformanceMetricsDto {

    private ThisMonth thisMonth;
    private Trends trends;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ThisMonth {
        private int jobsCompleted;
        private String avgCompletionTime;
        private double qualityRating;
        private int efficiencyRatio;
        private int firstPassQC;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Trends {
        private List<Integer> jobsCompleted;
        private List<Double> qualityRating;
    }
}
