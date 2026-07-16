package com.gms.backend.admin.branchManagement.service;

import com.gms.backend.admin.branchManagement.dto.BranchRequestDto;
import com.gms.backend.admin.branchManagement.dto.BranchResponseDto;
import com.gms.backend.admin.branchManagement.dto.DashboardSummaryDto;
import com.gms.backend.superadmin.organizations.entity.Branch;
import com.gms.backend.superadmin.organizations.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("adminBranchService")
@RequiredArgsConstructor
@SuppressWarnings("all")
public class BranchService {

    private final BranchRepository superadminBranchRepository;

    public List<BranchResponseDto> getAllBranches() {
        return superadminBranchRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    public BranchResponseDto getBranch(Long id) {
        Branch branch = superadminBranchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Branch not found"));
        return convertToDto(branch);
    }

    public BranchResponseDto updateBranch(Long id, BranchRequestDto request) {
        Branch branch = superadminBranchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Branch not found"));

        branch.setBranchName(request.getBranchName());
        branch.setBranchCode(request.getBranchCode());
        branch.setManagerName(request.getSupervisor());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setEmployeeCount(request.getEmployees());
        branch.setMonthlyRevenue(request.getRevenue());
        branch.setPerformanceScore(request.getPerformance());
        branch.setStatus(request.getStatus());

        return convertToDto(superadminBranchRepository.save(branch));
    }

    public List<BranchResponseDto> getBranchesByStatus(String status) {
        return superadminBranchRepository.findByStatus(status)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    public List<BranchResponseDto> searchBranch(String keyword) {
        return superadminBranchRepository.findByBranchNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    public DashboardSummaryDto getDashboardSummary() {
        List<Branch> branches = superadminBranchRepository.findAll();
        long totalBranches = branches.size();

        long totalEmployees = branches.stream()
                .mapToLong(b -> b.getEmployeeCount() == null ? 0 : b.getEmployeeCount())
                .sum();

        double totalRevenue = branches.stream()
                .mapToDouble(b -> b.getMonthlyRevenue() == null ? 0 : b.getMonthlyRevenue())
                .sum();

        double avgPerformance = branches.stream()
                .mapToDouble(b -> b.getPerformanceScore() == null ? 0 : b.getPerformanceScore())
                .average()
                .orElse(0);

        return DashboardSummaryDto.builder()
                .totalBranches(totalBranches)
                .totalEmployees(totalEmployees)
                .totalRevenue(totalRevenue)
                .avgPerformance(avgPerformance)
                .build();
    }

    private BranchResponseDto convertToDto(Branch branch) {
        return BranchResponseDto.builder()
                .id(branch.getBranchId())
                .branchName(branch.getBranchName())
                .branchCode(branch.getBranchCode())
                .supervisor(branch.getManagerName())
                .location(branch.getCity() != null ? branch.getCity() : "Assigned Location")
                .address(branch.getAddress())
                .city(branch.getCity())
                .state(branch.getState())
                .employees(branch.getEmployeeCount() != null ? branch.getEmployeeCount() : 0)
                .revenue(branch.getMonthlyRevenue() != null ? branch.getMonthlyRevenue() : 0.0)
                .performance(branch.getPerformanceScore() != null ? branch.getPerformanceScore() : 0.0)
                .status(branch.getStatus() != null ? branch.getStatus() : "Active")
                .gst(branch.getGst())
                .pan(branch.getPan())
                .tan(branch.getTan())
                .contactPhone(branch.getContactPhone())
                .contactEmail(branch.getContactEmail())
                .startTime(branch.getStartTime())
                .endTime(branch.getEndTime())
                .workingDays(branch.getWorkingDays())
                .build();
    }
}