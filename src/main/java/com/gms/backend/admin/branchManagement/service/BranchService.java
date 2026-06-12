package com.gms.backend.admin.branchManagement.service;

import com.gms.backend.admin.branchManagement.dto.BranchRequestDto;
import com.gms.backend.admin.branchManagement.dto.BranchResponseDto;
import com.gms.backend.admin.branchManagement.dto.DashboardSummaryDto;
import com.gms.backend.admin.branchManagement.entity.Branch;
import com.gms.backend.admin.branchManagement.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BranchService {

    private final BranchRepository repository;

    public List<BranchResponseDto> getAllBranches() {

        return repository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    public BranchResponseDto getBranch(UUID id) {

        Branch branch = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found"));

        return convertToDto(branch);
    }

    public BranchResponseDto createBranch(
            BranchRequestDto request) {

        Branch branch = Branch.builder()
                .id(UUID.randomUUID())
                .branchName(request.getBranchName())
                .branchCode(request.getBranchCode())
                .supervisor(request.getSupervisor())
                .location(request.getLocation())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .employeeCount(request.getEmployeeCount())
                .monthlyRevenue(request.getMonthlyRevenue())
                .performancePercentage(request.getPerformancePercentage())
                .status(request.getStatus())
                .build();

        return convertToDto(repository.save(branch));
    }

    public BranchResponseDto updateBranch(
            UUID id,
            BranchRequestDto request) {

        Branch branch = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Branch not found"));

        branch.setBranchName(request.getBranchName());
        branch.setBranchCode(request.getBranchCode());
        branch.setSupervisor(request.getSupervisor());
        branch.setLocation(request.getLocation());
        branch.setAddress(request.getAddress());
        branch.setCity(request.getCity());
        branch.setState(request.getState());
        branch.setEmployeeCount(request.getEmployeeCount());
        branch.setMonthlyRevenue(request.getMonthlyRevenue());
        branch.setPerformancePercentage(request.getPerformancePercentage());
        branch.setStatus(request.getStatus());

        return convertToDto(repository.save(branch));
    }

    public void deleteBranch(UUID id) {

        repository.deleteById(id);
    }

    public List<BranchResponseDto> getBranchesByStatus(
            String status) {

        return repository.findByStatus(status)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    public List<BranchResponseDto> searchBranch(
            String keyword) {

        return repository.findByBranchNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    public DashboardSummaryDto getDashboardSummary() {

        List<Branch> branches = repository.findAll();

        long totalBranches = branches.size();

        long totalEmployees = branches.stream()
                .mapToLong(b ->
                        b.getEmployeeCount() == null ? 0 :
                                b.getEmployeeCount())
                .sum();

        double totalRevenue = branches.stream()
                .mapToDouble(b ->
                        b.getMonthlyRevenue() == null ? 0 :
                                b.getMonthlyRevenue())
                .sum();

        double avgPerformance = branches.stream()
                .mapToDouble(b ->
                        b.getPerformancePercentage() == null ? 0 :
                                b.getPerformancePercentage())
                .average()
                .orElse(0);

        return DashboardSummaryDto.builder()
                .totalBranches(totalBranches)
                .totalEmployees(totalEmployees)
                .totalRevenue(totalRevenue)
                .avgPerformance(avgPerformance)
                .build();
    }

    private BranchResponseDto convertToDto(
            Branch branch) {

        return BranchResponseDto.builder()
                .id(branch.getId())
                .branchName(branch.getBranchName())
                .branchCode(branch.getBranchCode())
                .supervisor(branch.getSupervisor())
                .location(branch.getLocation())
                .address(branch.getAddress())
                .city(branch.getCity())
                .state(branch.getState())
                .employeeCount(branch.getEmployeeCount())
                .monthlyRevenue(branch.getMonthlyRevenue())
                .performancePercentage(branch.getPerformancePercentage())
                .status(branch.getStatus())
                .build();
    }
}