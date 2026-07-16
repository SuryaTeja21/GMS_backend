package com.gms.backend.inventory.stockmanagement.service;

import com.gms.backend.inventory.items.entity.InventoryItem;
import com.gms.backend.inventory.items.repository.InventoryRepository;
import com.gms.backend.inventory.stockmanagement.dto.*;
import com.gms.backend.inventory.stockmanagement.entity.StockMovement;
import com.gms.backend.inventory.stockmanagement.entity.StockMovement.MovementType;
import com.gms.backend.inventory.stockmanagement.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service("inventoryStockmanagementStockMovementService")
@RequiredArgsConstructor
public class StockMovementService {

    private final StockMovementRepository repo;
    private final InventoryRepository inventoryRepo;

    // Items dropdown — all 3 modals
    public List<ItemDropdownDto> getItemsForDropdown() {
        return inventoryRepo.findAll().stream()
                .map(i -> new ItemDropdownDto(i.getId().longValue(), i.getSku(), i.getItemName()))
                .collect(Collectors.toList());
    }

    // ── Summary cards ──────────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public StockSummaryDTO getSummary() {
        Object[] result = repo.getSummary();
        Object[] row    = (Object[]) result[0];
        long total       = row[0] != null ? ((Number) row[0]).longValue() : 0L;
        long inward      = row[1] != null ? ((Number) row[1]).longValue() : 0L;
        long outward     = row[2] != null ? ((Number) row[2]).longValue() : 0L;
        long adjustments = row[3] != null ? ((Number) row[3]).longValue() : 0L;
        return new StockSummaryDTO(total, inward, outward, adjustments);
    }

    // ── All movements — main table ─────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<StockMovementDto> getAllMovements() {
        return repo.findAllByOrderByDateTimeDesc()
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    // ── Filter by type — dropdown ──────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<StockMovementDto> getByType(String type) {
        MovementType movementType;
        try {
            movementType = MovementType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid type '" + type + "'. Allowed: INWARD, OUTWARD, ADJUSTMENT");
        }
        return repo.findByMovementTypeOrderByDateTimeDesc(movementType)
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    // ── Search — search bar ────────────────────────────────────────────────
    @Transactional(readOnly = true)
    public List<StockMovementDto> search(String q) {
        return repo.search(q.trim())
                .stream().map(this::toDto).collect(Collectors.toList());
    }

    // ── GRN / Inward ──────────────────────────────────────────────────────
    @Transactional
    public StockMovementDto createGrn(GrnCreateDto dto, String createdBy) {
        Long itemId = dto.getItemId();
        if (itemId == null) throw new IllegalArgumentException("itemId is required");
        InventoryItem item = inventoryRepo.findById(itemId.intValue())
                .orElseThrow(() -> new RuntimeException("Item not found: " + itemId));

        // Update live stock
        item.setStockQuantity((item.getStockQuantity() != null ? item.getStockQuantity() : 0) + dto.getQuantity());
        inventoryRepo.save(item);

        StockMovement movement = StockMovement.builder()
                .itemId(itemId)
                .itemSku(item.getSku())
                .itemName(item.getItemName())
                .quantity(dto.getQuantity())
                .movementType(MovementType.INWARD)
                .referenceId(dto.getReferenceId())
                .createdBy(createdBy)
                .notes(dto.getNotes())
                .build();
        log.info("GRN created: ref={}", dto.getReferenceId());
        return toDto(repo.save(movement));
    }

    // ── Issue Parts / Outward ─────────────────────────────────────────────
    @Transactional
    public StockMovementDto createIssueParts(IssuePartsCreateDto dto, String createdBy) {
        Long itemId = dto.getItemId();
        if (itemId == null) throw new IllegalArgumentException("itemId is required");
        InventoryItem item = inventoryRepo.findById(itemId.intValue())
                .orElseThrow(() -> new RuntimeException("Item not found: " + itemId));

        // Update live stock
        item.setStockQuantity((item.getStockQuantity() != null ? item.getStockQuantity() : 0) - dto.getQuantity());
        inventoryRepo.save(item);

        StockMovement movement = StockMovement.builder()
                .itemId(itemId)
                .itemSku(item.getSku())
                .itemName(item.getItemName())
                .quantity(dto.getQuantity())
                .movementType(MovementType.OUTWARD)
                .referenceId(dto.getReferenceId())
                .createdBy(createdBy)
                .notes(dto.getNotes())
                .build();
        log.info("Issue Parts: ref={}", dto.getReferenceId());
        return toDto(repo.save(movement));
    }

    // ── Stock Adjustment ──────────────────────────────────────────────────
    @Transactional
    public StockMovementDto createAdjustment(AdjustmentCreateDto dto, String createdBy) {
        Long itemId = dto.getItemId();
        if (itemId == null) throw new IllegalArgumentException("itemId is required");
        InventoryItem item = inventoryRepo.findById(itemId.intValue())
                .orElseThrow(() -> new RuntimeException("Item not found: " + itemId));

        // Update live stock (quantity can be negative for adjustments)
        item.setStockQuantity((item.getStockQuantity() != null ? item.getStockQuantity() : 0) + dto.getQuantity());
        inventoryRepo.save(item);

        StockMovement movement = StockMovement.builder()
                .itemId(itemId)
                .itemSku(item.getSku())
                .itemName(item.getItemName())
                .quantity(dto.getQuantity())        // negative allowed
                .movementType(MovementType.ADJUSTMENT)
                .referenceId(dto.getReferenceId())
                .createdBy(createdBy)
                .notes(dto.getNotes())              // mandatory reason
                .build();
        log.info("Adjustment: ref={}", dto.getReferenceId());
        return toDto(repo.save(movement));
    }

    // ── Mapper ────────────────────────────────────────────────────────────
    private StockMovementDto toDto(StockMovement s) {
        return StockMovementDto.builder()
                .id(s.getId())
                .itemSku(s.getItemSku())
                .itemName(s.getItemName())
                .quantity(s.getQuantity())
                .movementType(s.getMovementType() != null ? s.getMovementType().name() : null)
                .referenceId(s.getReferenceId())
                .createdBy(s.getCreatedBy())
                .notes(s.getNotes())
                .dateTime(s.getDateTime())
                .build();
    }
}
