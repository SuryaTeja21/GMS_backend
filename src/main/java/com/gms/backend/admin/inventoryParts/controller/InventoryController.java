package com.gms.backend.admin.inventoryParts.controller;

import com.gms.backend.admin.inventoryParts.dto.InventoryAllocationRequestDto;
import com.gms.backend.admin.inventoryParts.dto.InventoryDashboardDto;
import com.gms.backend.admin.inventoryParts.dto.InventoryRequestDto;
import com.gms.backend.admin.inventoryParts.dto.InventoryResponseDto;
import com.gms.backend.admin.inventoryParts.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@CrossOrigin
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping
    public InventoryResponseDto create(
            @RequestBody InventoryRequestDto dto) {

        return inventoryService.create(dto);
    }

    @GetMapping
    public List<InventoryResponseDto> getAll() {
        return inventoryService.getAll();
    }

    @GetMapping("/{id}")
    public InventoryResponseDto getById(
            @PathVariable Integer id) {

        return inventoryService.getById(id);
    }

    @PutMapping("/{id}")
    public InventoryResponseDto update(
            @PathVariable Integer id,
            @RequestBody InventoryRequestDto dto) {

        return inventoryService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(
            @PathVariable Integer id) {

        inventoryService.delete(id);
    }

    @GetMapping("/dashboard")
    public InventoryDashboardDto dashboard() {
        return inventoryService.getDashboard();
    }

    @GetMapping("/low-stock")
    public List<InventoryResponseDto> lowStock() {
        return inventoryService.getLowStockItems();
    }

    @PostMapping("/{id}/allocate")
    public InventoryResponseDto allocate(
            @PathVariable Integer id,
            @RequestBody InventoryAllocationRequestDto dto) {

        return inventoryService.allocate(id, dto);
    }

    @GetMapping("/search")
    public List<InventoryResponseDto> search(
            @RequestParam String keyword) {

        return inventoryService.search(keyword);
    }

    @GetMapping("/category/{category}")
    public List<InventoryResponseDto> getByCategory(
            @PathVariable String category) {

        return inventoryService.getByCategory(category);
    }

    @GetMapping("/branch/{branchId}")
    public List<InventoryResponseDto> getByBranch(
            @PathVariable Integer branchId) {

        return inventoryService.getByBranch(branchId);
    }
}