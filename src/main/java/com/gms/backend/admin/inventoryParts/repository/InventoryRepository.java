package com.gms.backend.admin.inventoryParts.repository;

import com.gms.backend.admin.inventoryParts.entity.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InventoryRepository
        extends JpaRepository<InventoryEntity, Integer> {

    List<InventoryEntity> findByPartNameContainingIgnoreCase(
            String keyword);

    List<InventoryEntity> findByCategoryIgnoreCase(
            String category);

    List<InventoryEntity> findByBranchId(
            Integer branchId);

}