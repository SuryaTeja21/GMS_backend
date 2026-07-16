package com.gms.backend.admin.inventoryParts.controller;

import com.gms.backend.admin.inventoryParts.dto.InventoryDashboardDto;
import com.gms.backend.admin.inventoryParts.dto.InventoryResponseDto;
import com.gms.backend.admin.inventoryParts.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminInventoryController")
@RequestMapping("/api/admin/inventory")
@RequiredArgsConstructor

public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public List<InventoryResponseDto> getAll() {
        return inventoryService.getAll();
    }

    @GetMapping("/{id}")
    public InventoryResponseDto getById(
            @PathVariable Integer id) {

        return inventoryService.getById(id);
    }

    @GetMapping("/dashboard")
    public InventoryDashboardDto dashboard() {
        return inventoryService.getDashboard();
    }

    @GetMapping("/low-stock")
    public List<InventoryResponseDto> lowStock() {
        return inventoryService.getLowStockItems();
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
