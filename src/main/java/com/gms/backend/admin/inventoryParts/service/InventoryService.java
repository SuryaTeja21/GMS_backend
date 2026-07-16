package com.gms.backend.admin.inventoryParts.service;

import com.gms.backend.admin.inventoryParts.dto.*;
import com.gms.backend.admin.inventoryParts.entity.InventoryEntity;
import com.gms.backend.admin.inventoryParts.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service("adminInventoryService")
@RequiredArgsConstructor
@SuppressWarnings("all")
public class InventoryService {

    private final InventoryRepository inventoryRepository;


    public InventoryResponseDto create(InventoryRequestDto dto) {

        InventoryEntity inventory = new InventoryEntity();

        inventory.setOrganizationId(dto.getOrganizationId());
        inventory.setBranchId(dto.getBranchId());
        inventory.setPartName(dto.getPartName());
        inventory.setSku(dto.getSku());
        inventory.setCategory(dto.getCategory());
        inventory.setQuantity(dto.getQuantity());
        inventory.setReorderLevel(dto.getReorderLevel());
        inventory.setUnitPrice(dto.getUnitPrice());
        inventory.setLastRestocked(LocalDateTime.now());

        return convertToDto(
                inventoryRepository.save(inventory));
    }


    public List<InventoryResponseDto> getAll() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }


    public InventoryResponseDto getById(Integer id) {

        InventoryEntity inventory =
                inventoryRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Inventory item not found with id: " + id));

        return convertToDto(inventory);
    }


    public InventoryResponseDto update(Integer id,
                                       InventoryRequestDto dto) {

        InventoryEntity inventory =
                inventoryRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Inventory item not found with id: " + id));

        inventory.setOrganizationId(dto.getOrganizationId());
        inventory.setBranchId(dto.getBranchId());
        inventory.setPartName(dto.getPartName());
        inventory.setSku(dto.getSku());
        inventory.setCategory(dto.getCategory());
        inventory.setQuantity(dto.getQuantity());
        inventory.setReorderLevel(dto.getReorderLevel());
        inventory.setUnitPrice(dto.getUnitPrice());

        inventory.setLastRestocked(LocalDateTime.now());

        return convertToDto(
                inventoryRepository.save(inventory));
    }


    public void delete(Integer id) {

        InventoryEntity inventory =
                inventoryRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Inventory item not found with id: " + id));

        inventoryRepository.delete(inventory);
    }


    public InventoryDashboardDto getDashboard() {

        List<InventoryEntity> items =
                inventoryRepository.findAll();

        long totalItems = items.size();

        long lowStockAlerts = items.stream()
                .filter(item ->
                        item.getQuantity() != null
                                && item.getReorderLevel() != null
                                && item.getQuantity()
                                <= item.getReorderLevel())
                .count();

        long totalUnits = items.stream()
                .mapToLong(item ->
                        item.getQuantity() == null
                                ? 0
                                : item.getQuantity())
                .sum();

        BigDecimal totalValue = items.stream()
                .map(item -> {

                    BigDecimal price =
                            item.getUnitPrice() == null
                                    ? BigDecimal.ZERO
                                    : item.getUnitPrice();

                    Integer quantity =
                            item.getQuantity() == null
                                    ? 0
                                    : item.getQuantity();

                    return price.multiply(
                            BigDecimal.valueOf(quantity));
                })
                .reduce(BigDecimal.ZERO,
                        BigDecimal::add);

        InventoryDashboardDto dto =
                new InventoryDashboardDto();

        dto.setTotalItems(totalItems);
        dto.setLowStockAlerts(lowStockAlerts);
        dto.setTotalUnits(totalUnits);
        dto.setTotalValue(totalValue);

        return dto;
    }


    public List<InventoryResponseDto> getLowStockItems() {

        return inventoryRepository.findAll()
                .stream()
                .filter(item ->
                        item.getQuantity() != null
                                && item.getReorderLevel() != null
                                && item.getQuantity()
                                <= item.getReorderLevel())
                .map(this::convertToDto)
                .toList();
    }


    public InventoryResponseDto allocate(
            Integer id,
            InventoryAllocationRequestDto dto) {

        InventoryEntity inventory =
                inventoryRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Inventory item not found with id: " + id));

        if (dto.getQuantity() == null
                || dto.getQuantity() <= 0) {

            throw new RuntimeException(
                    "Allocation quantity must be greater than zero");
        }

        if (dto.getQuantity()
                > inventory.getQuantity()) {

            throw new RuntimeException(
                    "Insufficient inventory stock");
        }

        inventory.setQuantity(
                inventory.getQuantity()
                        - dto.getQuantity());

        inventory.setLastRestocked(
                LocalDateTime.now());

        return convertToDto(
                inventoryRepository.save(inventory));
    }


    public List<InventoryResponseDto> search(
            String keyword) {

        return inventoryRepository
                .findByPartNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::convertToDto)
                .toList();
    }


    public List<InventoryResponseDto> getByCategory(
            String category) {

        return inventoryRepository
                .findByCategoryIgnoreCase(category)
                .stream()
                .map(this::convertToDto)
                .toList();
    }


    public List<InventoryResponseDto> getByBranch(
            Integer branchId) {

        return inventoryRepository
                .findByBranchId(branchId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    private InventoryResponseDto convertToDto(
            InventoryEntity inventory) {

        InventoryResponseDto dto =
                new InventoryResponseDto();

        dto.setId(inventory.getId());
        dto.setOrganizationId(
                inventory.getOrganizationId());
        dto.setBranchId(
                inventory.getBranchId());

        dto.setPartName(
                inventory.getPartName());

        dto.setSku(
                inventory.getSku());

        dto.setCategory(
                inventory.getCategory());

        dto.setQuantity(
                inventory.getQuantity());

        dto.setReorderLevel(
                inventory.getReorderLevel());

        dto.setUnitPrice(
                inventory.getUnitPrice());

        dto.setLastRestocked(
                inventory.getLastRestocked());

        dto.setCreatedAt(
                inventory.getCreatedAt());

        dto.setUpdatedAt(
                inventory.getUpdatedAt());

        String status = "IN_STOCK";

        if (inventory.getQuantity() != null
                && inventory.getReorderLevel() != null
                && inventory.getQuantity() <= inventory.getReorderLevel()) {

            status = "LOW_STOCK";
        }

        dto.setStatus(status);

        return dto;
    }
}