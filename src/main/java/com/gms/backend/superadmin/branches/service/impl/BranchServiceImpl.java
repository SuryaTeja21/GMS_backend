package com.gms.backend.superadmin.branches.service.impl;

import com.gms.backend.superadmin.branches.dto.BranchRequestDto;
import com.gms.backend.superadmin.branches.dto.BranchResponseDto;
import com.gms.backend.superadmin.branches.entity.BranchEntity;
import com.gms.backend.superadmin.branches.repository.BranchRepository;
import com.gms.backend.superadmin.branches.service.BranchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final BranchRepository branchRepository;

    @Override
    public BranchResponseDto createBranch(BranchRequestDto dto) {

        BranchEntity entity = new BranchEntity();

        mapRequestToEntity(dto, entity);

        return mapToResponse(branchRepository.save(entity));
    }

    @Override
    public List<BranchResponseDto> getAllBranches() {
        return branchRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public BranchResponseDto getBranchById(Long id) {

        BranchEntity entity = branchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Branch Not Found"));

        return mapToResponse(entity);
    }

    @Override
    public BranchResponseDto updateBranch(Long id, BranchRequestDto dto) {

        BranchEntity entity = branchRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Branch Not Found"));

        mapRequestToEntity(dto, entity);

        return mapToResponse(branchRepository.save(entity));
    }

    @Override
    public void deleteBranch(Long id) {
        branchRepository.deleteById(id);
    }

    private void mapRequestToEntity(
            BranchRequestDto dto,
            BranchEntity entity) {

        entity.setBranchCode(dto.getBranchCode());
        entity.setBranchName(dto.getBranchName());
        entity.setOrganizationId(dto.getOrganizationId());
        entity.setStatus(dto.getStatus());
        entity.setAddress(dto.getAddress());
        entity.setCity(dto.getCity());
        entity.setState(dto.getState());
        entity.setPincode(dto.getPincode());
        entity.setManagerName(dto.getManagerName());
        entity.setContactPhone(dto.getContactPhone());
        entity.setContactEmail(dto.getContactEmail());
        entity.setLatitude(dto.getLatitude());
        entity.setLongitude(dto.getLongitude());
        entity.setCategory(dto.getCategory());
        entity.setRating(dto.getRating());
        entity.setPerformanceScore(dto.getPerformanceScore());
        entity.setEmployeeCount(dto.getEmployeeCount());
        entity.setMonthlyRevenue(dto.getMonthlyRevenue());
        entity.setParentBranch(dto.getParentBranch());
        entity.setDescription(dto.getDescription());
        entity.setGst(dto.getGst());
        entity.setPan(dto.getPan());
        entity.setTan(dto.getTan());
        entity.setWorkingDays(dto.getWorkingDays());
        entity.setStartTime(dto.getStartTime());
        entity.setEndTime(dto.getEndTime());
        entity.setBreakDuration(dto.getBreakDuration());
        entity.setServiceCapacity(dto.getServiceCapacity());
        entity.setHolidays(dto.getHolidays());
        entity.setShiftType(dto.getShiftType());
        entity.setServices(dto.getServices());
        entity.setPartsMarkup(dto.getPartsMarkup());
        entity.setLaborRate(dto.getLaborRate());
        entity.setMaxDiscount(dto.getMaxDiscount());
        entity.setTaxType(dto.getTaxType());
        entity.setIsInfoAccurate(dto.getIsInfoAccurate());
        entity.setIsDetailsVerified(dto.getIsDetailsVerified());
        entity.setIsActionUnderstood(dto.getIsActionUnderstood());
    }

    private BranchResponseDto mapToResponse(
            BranchEntity entity) {

        BranchResponseDto dto = new BranchResponseDto();

        dto.setId(entity.getId());
        dto.setBranchCode(entity.getBranchCode());
        dto.setBranchName(entity.getBranchName());
        dto.setOrganizationId(entity.getOrganizationId());
        dto.setStatus(entity.getStatus());
        dto.setAddress(entity.getAddress());
        dto.setCity(entity.getCity());
        dto.setState(entity.getState());
        dto.setPincode(entity.getPincode());
        dto.setManagerName(entity.getManagerName());
        dto.setContactPhone(entity.getContactPhone());
        dto.setContactEmail(entity.getContactEmail());
        dto.setLatitude(entity.getLatitude());
        dto.setLongitude(entity.getLongitude());
        dto.setCategory(entity.getCategory());
        dto.setRating(entity.getRating());
        dto.setPerformanceScore(entity.getPerformanceScore());
        dto.setEmployeeCount(entity.getEmployeeCount());
        dto.setMonthlyRevenue(entity.getMonthlyRevenue());
        dto.setParentBranch(entity.getParentBranch());
        dto.setDescription(entity.getDescription());
        dto.setGst(entity.getGst());
        dto.setPan(entity.getPan());
        dto.setTan(entity.getTan());
        dto.setWorkingDays(entity.getWorkingDays());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setBreakDuration(entity.getBreakDuration());
        dto.setServiceCapacity(entity.getServiceCapacity());
        dto.setHolidays(entity.getHolidays());
        dto.setShiftType(entity.getShiftType());
        dto.setServices(entity.getServices());
        dto.setPartsMarkup(entity.getPartsMarkup());
        dto.setLaborRate(entity.getLaborRate());
        dto.setMaxDiscount(entity.getMaxDiscount());
        dto.setTaxType(entity.getTaxType());
        dto.setIsInfoAccurate(entity.getIsInfoAccurate());
        dto.setIsDetailsVerified(entity.getIsDetailsVerified());
        dto.setIsActionUnderstood(entity.getIsActionUnderstood());

        return dto;
    }
}