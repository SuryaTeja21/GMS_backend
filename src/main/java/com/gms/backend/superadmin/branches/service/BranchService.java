package com.gms.backend.superadmin.branches.service;

import com.gms.backend.superadmin.branches.dto.BranchRequestDto;
import java.util.List;
import java.util.Map;

/**
 * Branch service contract.
 * All query logic lives in the implementation; controller stays thin.
 */
public interface BranchService {

    /** GET /api/super-admin/branches  (optional organizationId filter) */
    List<Map<String, Object>> getBranches(Long organizationId);

    /** GET /api/super-admin/branches/{branchId} */
    Map<String, Object> getBranchById(Long branchId);

    /** POST /api/super-admin/branches */
    void createBranch(BranchRequestDto dto);

    /** PUT /api/super-admin/branches/{branchId} */
    void updateBranch(Long branchId, Map<String, Object> fields);

    /** PUT /api/super-admin/branches/{branchId}/status */
    void changeBranchStatus(Long branchId, String status);
}
