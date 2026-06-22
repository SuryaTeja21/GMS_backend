package com.gms.backend.superadmin.branches.controller;

import com.gms.backend.superadmin.branches.dto.*;
import com.gms.backend.superadmin.branches.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/branches")
@RequiredArgsConstructor
public class BranchController {

    private final BranchService branchService;

    @PostMapping
    public BranchResponseDto createBranch(
            @RequestBody BranchRequestDto dto) {
        return branchService.createBranch(dto);
    }

    @GetMapping
    public List<BranchResponseDto> getAllBranches() {
        return branchService.getAllBranches();
    }

    @GetMapping("/{id}")
    public BranchResponseDto getBranchById(
            @PathVariable Long id) {
        return branchService.getBranchById(id);
    }

    @PutMapping("/{id}")
    public BranchResponseDto updateBranch(
            @PathVariable Long id,
            @RequestBody BranchRequestDto dto) {
        return branchService.updateBranch(id, dto);
    }

    @DeleteMapping("/{id}")
    public String deleteBranch(
            @PathVariable Long id) {

        branchService.deleteBranch(id);
        return "Branch Deleted Successfully";
    }
}
