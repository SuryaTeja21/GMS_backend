package com.gms.backend.hr.performance.service;

import com.gms.backend.hr.performance.dto.*;
import com.gms.backend.hr.performance.entity.*;
import com.gms.backend.hr.performance.repository.*;
import com.gms.backend.hr.employeemaster.entity.EmployeeMasterEntity;
import com.gms.backend.hr.employeemaster.repository.EmployeeMasterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service("hrPerformancePerformanceService")
@RequiredArgsConstructor
@SuppressWarnings("all")
public class PerformanceService {

    private final PerformanceRepository repository;

    private final AppraisalCycleRepository
            appraisalCycleRepository;

    private final EmployeeMasterRepository employeeMasterRepository;

    private final JdbcTemplate jdbcTemplate;

    // Dashboard Statistics
    public DashboardStatsDto getDashboardStats() {

        long pendingReviews =
                repository.countByStatus("PENDING");

        long completedReviews =
                repository.countByStatus("COMPLETED");

        List<PerformanceReview> reviews =
                repository.findAll();

        double averageScore =
                reviews.stream()
                        .mapToDouble(
                                PerformanceReview::getOverallScore)
                        .average()
                        .orElse(0.0);

        return DashboardStatsDto.builder()
                .pendingReviews(pendingReviews)
                .completedReviews(completedReviews)
                .averageScore(averageScore)
                .build();
    }

    // Get All Reviews
    public List<PerformanceReviewResponseDto>
    getAllReviews() {

        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Get Review By Id
    public PerformanceReviewResponseDto
    getReviewById(Long id) {

        PerformanceReview review =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Review not found"));

        return mapToResponse(review);
    }

    // Create Review
    public PerformanceReviewResponseDto
    createReview(
            PerformanceReviewRequestDto request) {

        PerformanceReview review =
                PerformanceReview.builder()
                        .employeeId(request.getEmployeeId())
                        .cycleId(request.getCycleId())
                        .reviewerId(request.getReviewerId())
                        .employeeName(request.getEmployeeName())
                        .employeeCode(request.getEmployeeCode())
                        .cycle(request.getCycle())
                        .reviewer(request.getReviewer())
                        .reviewDate(request.getReviewDate())
                        .overallScore(request.getOverallScore())
                        .automatedScore(request.getAutomatedScore())
                        .hrOverrideScore(request.getHrOverrideScore())
                        .status(request.getStatus())
                        .comments(request.getComments())
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();

        return mapToResponse(
                repository.save(review));
    }

    // Update Review
    public PerformanceReviewResponseDto
    updateReview(
            Long id,
            PerformanceReviewRequestDto request) {

        PerformanceReview review =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Review not found"));

        if (request.getEmployeeId() != null) review.setEmployeeId(request.getEmployeeId());
        if (request.getCycleId() != null) review.setCycleId(request.getCycleId());
        if (request.getReviewerId() != null) review.setReviewerId(request.getReviewerId());
        
        if (request.getEmployeeName() != null) review.setEmployeeName(request.getEmployeeName());
        if (request.getEmployeeCode() != null) review.setEmployeeCode(request.getEmployeeCode());
        if (request.getCycle() != null) review.setCycle(request.getCycle());
        if (request.getReviewer() != null) review.setReviewer(request.getReviewer());
        if (request.getReviewDate() != null) review.setReviewDate(request.getReviewDate());
        
        if (request.getOverallScore() != null) review.setOverallScore(request.getOverallScore());
        if (request.getAutomatedScore() != null) review.setAutomatedScore(request.getAutomatedScore());
        if (request.getHrOverrideScore() != null) review.setHrOverrideScore(request.getHrOverrideScore());
        
        if (request.getStatus() != null) review.setStatus(request.getStatus());
        if (request.getComments() != null) review.setComments(request.getComments());

        review.setUpdatedAt(
                LocalDateTime.now());

        return mapToResponse(
                repository.save(review));
    }

    // Delete Review
    public String deleteReview(Long id) {

        PerformanceReview review =
                repository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Review not found"));

        repository.delete(review);

        return "Review deleted successfully";
    }

    // Create Appraisal Cycle
    public AppraisalCycleDto
    createCycle(
            AppraisalCycleDto request) {

        AppraisalCycle cycle =
                AppraisalCycle.builder()
                        .cycleName(request.getCycleName())
                        .startDate(request.getStartDate())
                        .endDate(request.getEndDate())
                        .status(request.getStatus())
                        .createdAt(LocalDateTime.now())
                        .build();

        AppraisalCycle saved =
                appraisalCycleRepository.save(cycle);

        // Auto-create PENDING performance reviews for all active employees
        List<EmployeeMasterEntity> employees = employeeMasterRepository.findAll();
        for (EmployeeMasterEntity emp : employees) {
            if (emp.getStatus() == null || "ACTIVE".equalsIgnoreCase(emp.getStatus())) {
                Double automatedScore = calculateAutomatedScore(emp);
                
                PerformanceReview review = PerformanceReview.builder()
                        .employeeId(emp.getId())
                        .cycleId(saved.getCycleId())
                        .employeeName(emp.getFullName())
                        .employeeCode(emp.getUserCode())
                        .cycle(saved.getCycleName())
                        .status("PENDING")
                        .reviewDate(saved.getEndDate())
                        .overallScore(0.0)
                        .automatedScore(automatedScore)
                        .reviewerId(null)
                        .reviewer(request.getReviewerName() != null && !request.getReviewerName().trim().isEmpty() ? request.getReviewerName() : "Pending Assignment")
                        .comments("Pending review")
                        .createdAt(LocalDateTime.now())
                        .updatedAt(LocalDateTime.now())
                        .build();
                repository.save(review);
            }
        }

        return mapCycleResponse(saved);
    }

    private Double calculateAutomatedScore(EmployeeMasterEntity emp) {
        String designation = emp.getRole();
        if (designation == null) return null;
        
        try {
            if (designation.toLowerCase().contains("mechanic")) {
                // Average customer rating for this mechanic
                String sql = "SELECT AVG(overall_rating) FROM customer_feedback WHERE mechanic_name = ?";
                Double avgRating = jdbcTemplate.queryForObject(sql, Double.class, emp.getFullName());
                
                // Fallback to reviews table if no feedback
                if (avgRating == null) {
                    sql = "SELECT AVG(overall_rating) FROM reviews WHERE mechanic_name = ?";
                    avgRating = jdbcTemplate.queryForObject(sql, Double.class, emp.getFullName());
                }
                
                if (avgRating != null) {
                    return Math.round(avgRating * 10.0) / 10.0;
                }
                return null;
            } else if (designation.toLowerCase().contains("inventory")) {
                // Stock accuracy (1 - (outOfStock / totalItems)) * 5
                String totalSql = "SELECT COUNT(*) FROM inventory_items";
                Integer totalItems = jdbcTemplate.queryForObject(totalSql, Integer.class);
                
                String outSql = "SELECT COUNT(*) FROM inventory_items WHERE current_stock = 0";
                Integer outOfStock = jdbcTemplate.queryForObject(outSql, Integer.class);
                
                if (totalItems != null && totalItems > 0 && outOfStock != null) {
                    double accuracy = 1.0 - ((double) outOfStock / totalItems);
                    return Math.round((accuracy * 5.0) * 10.0) / 10.0;
                }
                return 5.0; // Perfect if no items or no stockouts
            } else if (designation.toLowerCase().contains("advisor")) {
                // Average advisor rating (assume overall rating is strongly tied to advisor service)
                String sql = "SELECT AVG(advisor_rating) FROM customer_feedback";
                Double avgRating = jdbcTemplate.queryForObject(sql, Double.class);
                if (avgRating != null) {
                    return Math.round(avgRating * 10.0) / 10.0;
                }
                return null;
            }
        } catch (Exception e) {
            System.err.println("Error calculating automated score for " + emp.getFullName() + ": " + e.getMessage());
        }
        
        return null;
    }

    // Get All Cycles
    public List<AppraisalCycleDto>
    getAllCycles() {

        return appraisalCycleRepository.findAll()
                .stream()
                .map(this::mapCycleResponse)
                .collect(Collectors.toList());
    }

    // Review DTO Mapper
    private PerformanceReviewResponseDto
    mapToResponse(
            PerformanceReview review) {

        return PerformanceReviewResponseDto.builder()
                .reviewId(review.getReviewId())
                .employeeName(review.getEmployeeName())
                .employeeCode(review.getEmployeeCode())
                .cycle(review.getCycle())
                .reviewer(review.getReviewer())
                .reviewDate(review.getReviewDate())
                .overallScore(review.getOverallScore())
                .automatedScore(review.getAutomatedScore())
                .hrOverrideScore(review.getHrOverrideScore())
                .status(review.getStatus())
                .comments(review.getComments())
                .build();
    }

    // Cycle DTO Mapper
    private AppraisalCycleDto
    mapCycleResponse(
            AppraisalCycle cycle) {

        return AppraisalCycleDto.builder()
                .cycleId(cycle.getCycleId())
                .cycleName(cycle.getCycleName())
                .startDate(cycle.getStartDate())
                .endDate(cycle.getEndDate())
                .status(cycle.getStatus())
                .build();
    }
}
