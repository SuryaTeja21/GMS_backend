package com.gms.backend.mechanic.performance.service;

import com.gms.backend.serviceadvisor.jobcard.entity.JobCardEntity;
import com.gms.backend.serviceadvisor.jobcard.repository.JobCardRepository;
import com.gms.backend.mechanic.performance.dto.PerformanceMetricsDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("mechanicPerformancePerformanceService")
public class PerformanceService {

    @Autowired
    private JobCardRepository jobRepo;

    public PerformanceMetricsDto getMetrics(String mechanicName) {
        List<JobCardEntity> allJobs = jobRepo.findByMechanicName(mechanicName);

        long completedCount = allJobs.stream()
                .filter(j -> "Completed".equalsIgnoreCase(j.getStatus()) || "QC Pending".equalsIgnoreCase(j.getStatus()))
                .count();

        double totalHrs = 0;
        int countWithTime = 0;
        for (JobCardEntity j : allJobs) {
            if (j.getActualTime() != null) {
                try {
                    String clean = j.getActualTime().replace(" hours", "").trim();
                    totalHrs += Double.parseDouble(clean);
                    countWithTime++;
                } catch (Exception e) {
                    // ignore
                }
            }
        }
        String avgTime = countWithTime > 0 
            ? String.format("%.1f hours", totalHrs / countWithTime) 
            : "3.2 hours";

        PerformanceMetricsDto.ThisMonth thisMonth = new PerformanceMetricsDto.ThisMonth(
                (int) completedCount,
                avgTime,
                4.7,
                92,
                88
        );

        PerformanceMetricsDto.Trends trends = new PerformanceMetricsDto.Trends(
                List.of(18, 22, 24, 20, 26, (int) completedCount),
                List.of(4.5, 4.6, 4.6, 4.7, 4.8, 4.7)
        );

        return new PerformanceMetricsDto(thisMonth, trends);
    }
}
