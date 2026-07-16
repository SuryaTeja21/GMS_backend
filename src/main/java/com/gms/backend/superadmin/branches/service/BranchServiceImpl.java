package com.gms.backend.superadmin.branches.service;

import com.gms.backend.superadmin.branches.dto.BranchRequestDto;
import com.gms.backend.superadmin.branches.repository.BranchJdbcRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * BranchServiceImpl
 *
 * Thin service layer — delegates all SQL to BranchRepository.
 *
 * Frontend contract (branches.js + useBranchManagement.js):
 *   GET    /api/super-admin/branches              → list (optional ?organizationId=X)
 *   GET    /api/super-admin/branches/{id}         → single branch
 *   POST   /api/super-admin/branches              → create
 *   PUT    /api/super-admin/branches/{id}         → update (partial)
 *   PUT    /api/super-admin/branches/{id}/status  → status toggle
 */
@Service("superadminBranchesBranchServiceImpl")
@RequiredArgsConstructor
public class BranchServiceImpl implements BranchService {

    private final BranchJdbcRepository branchRepository;

    // ── GET ALL ─────────────────────────────────────────────────────────

    @Override
    public List<Map<String, Object>> getBranches(Long organizationId) {
        return sanitizeRows(branchRepository.findAll(organizationId));
    }

    // ── GET BY ID ────────────────────────────────────────────────────────

    @Override
    public Map<String, Object> getBranchById(Long branchId) {
        List<Map<String, Object>> rows = branchRepository.findById(branchId);
        if (rows.isEmpty()) return null;
        return sanitizeRow(rows.get(0));
    }

    // ── CREATE ───────────────────────────────────────────────────────────

    @Override
    public void createBranch(BranchRequestDto dto) {
        branchRepository.insert(dto);
    }

    // ── UPDATE (partial) ─────────────────────────────────────────────────

    @Override
    public void updateBranch(Long branchId, Map<String, Object> fields) {
        branchRepository.update(branchId, fields);
    }

    // ── STATUS CHANGE ────────────────────────────────────────────────────

    @Override
    public void changeBranchStatus(Long branchId, String status) {
        branchRepository.updateStatus(branchId, status);
    }

    // ── Helpers ──────────────────────────────────────────────────────────

    private List<Map<String, Object>> sanitizeRows(List<Map<String, Object>> rows) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) result.add(sanitizeRow(row));
        return result;
    }

    /** Convert byte[] columns (e.g. binary UUIDs) to hex strings. */
    private Map<String, Object> sanitizeRow(Map<String, Object> row) {
        Map<String, Object> clean = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            Object val = entry.getValue();
            if (val instanceof byte[]) {
                byte[] bytes = (byte[]) val;
                StringBuilder sb = new StringBuilder();
                for (byte b : bytes) sb.append(String.format("%02x", b));
                clean.put(entry.getKey(), sb.toString());
            } else {
                clean.put(entry.getKey(), val);
            }
        }
        return clean;
    }
}
