package com.gms.backend.superadmin.branches.service;

import com.gms.backend.superadmin.branches.dto.BranchRequestDto;
import com.gms.backend.superadmin.branches.dto.BranchResponseDto;

import java.util.List;

public interface BranchService {

    BranchResponseDto createBranch(BranchRequestDto dto);

    List<BranchResponseDto> getAllBranches();

    BranchResponseDto getBranchById(Long id);

    BranchResponseDto updateBranch(Long id,
                                   BranchRequestDto dto);

    void deleteBranch(Long id);
}
