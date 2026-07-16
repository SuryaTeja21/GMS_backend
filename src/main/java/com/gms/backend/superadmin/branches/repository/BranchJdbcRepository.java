package com.gms.backend.superadmin.branches.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.gms.backend.superadmin.branches.dto.BranchRequestDto;

import java.util.*;

/**
 * BranchJdbcRepository
 *
 * Holds all JdbcTemplate SQL operations for the branch_master table.
 * Renamed from BranchRepository to avoid name conflict with JPA BranchRepository.
 *
 * Operations:
 *   findAll(organizationId)  → SELECT all branches (optionally filtered by org)
 *   findById(branchId)       → SELECT single branch
 *   insert(dto)              → INSERT new branch
 *   update(branchId, fields) → UPDATE branch columns dynamically
 *   updateStatus(branchId, status) → UPDATE status only
 */
@Repository("superadminBranchesBranchJdbcRepository")
@RequiredArgsConstructor
public class BranchJdbcRepository {

    private final JdbcTemplate jdbcTemplate;

    private static final String BASE_SELECT =
        "SELECT b.*, o.organization_name " +
        "FROM branch_master b " +
        "LEFT JOIN organization_master o ON b.organization_id = o.organization_id";

    // ── SELECT ALL ────────────────────────────────────────────────────────

    public List<Map<String, Object>> findAll(Long organizationId) {
        if (organizationId != null) {
            return jdbcTemplate.queryForList(
                    BASE_SELECT + " WHERE b.organization_id = ?", organizationId);
        }
        return jdbcTemplate.queryForList(BASE_SELECT);
    }

    // ── SELECT BY ID ─────────────────────────────────────────────────────

    public List<Map<String, Object>> findById(Long branchId) {
        return jdbcTemplate.queryForList(
                BASE_SELECT + " WHERE b.branch_id = ?", branchId);
    }

    // ── INSERT ───────────────────────────────────────────────────────────

    public void insert(BranchRequestDto dto) {
        jdbcTemplate.update(
            "INSERT INTO branch_master " +
            "(organization_id, branch_code, branch_name, category, status, address, city, state, pincode, " +
            " manager_name, contact_phone, contact_email, parent_branch, description, gst, pan, tan, " +
            " working_days, start_time, end_time, break_duration, service_capacity, holidays, shift_type, " +
            " services, parts_markup, labor_rate, max_discount, tax_type, latitude, longitude, " +
            " is_info_accurate, is_details_verified, is_action_understood, created_at, updated_at) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW())",
            dto.getOrganizationId(),
            dto.getBranchCode(),
            dto.getBranchName(),
            dto.getCategory(),
            dto.getStatus() != null ? dto.getStatus() : "Active",
            dto.getAddress(),
            dto.getCity(),
            dto.getState(),
            dto.getPincode(),
            dto.getManagerName(),
            dto.getContactPhone(),
            dto.getContactEmail(),
            dto.getParentBranch(),
            dto.getDescription(),
            dto.getGst(),
            dto.getPan(),
            dto.getTan(),
            dto.getWorkingDays(),
            dto.getStartTime(),
            dto.getEndTime(),
            dto.getBreakDuration(),
            dto.getServiceCapacity(),
            dto.getHolidays(),
            dto.getShiftType(),
            dto.getServices(),
            dto.getPartsMarkup(),
            dto.getLaborRate(),
            dto.getMaxDiscount(),
            dto.getTaxType(),
            dto.getLatitude(),
            dto.getLongitude(),
            dto.getIsInfoAccurate()  != null && dto.getIsInfoAccurate()  ? 1 : 0,
            dto.getIsDetailsVerified() != null && dto.getIsDetailsVerified() ? 1 : 0,
            dto.getIsActionUnderstood() != null && dto.getIsActionUnderstood() ? 1 : 0
        );
    }

    // ── UPDATE (partial / dynamic fields) ────────────────────────────────

    public void update(Long branchId, Map<String, Object> fields) {
        List<String> setClauses = new ArrayList<>();
        List<Object> params    = new ArrayList<>();

        if (fields.containsKey("branchCode"))       { setClauses.add("branch_code = ?");         params.add(fields.get("branchCode")); }
        if (fields.containsKey("branchName"))       { setClauses.add("branch_name = ?");         params.add(fields.get("branchName")); }
        if (fields.containsKey("category"))         { setClauses.add("category = ?");            params.add(fields.get("category")); }
        if (fields.containsKey("status"))           { setClauses.add("status = ?");              params.add(fields.get("status")); }
        if (fields.containsKey("address"))          { setClauses.add("address = ?");             params.add(fields.get("address")); }
        if (fields.containsKey("city"))             { setClauses.add("city = ?");               params.add(fields.get("city")); }
        if (fields.containsKey("state"))            { setClauses.add("state = ?");              params.add(fields.get("state")); }
        if (fields.containsKey("pincode"))          { setClauses.add("pincode = ?");            params.add(fields.get("pincode")); }
        if (fields.containsKey("managerName"))      { setClauses.add("manager_name = ?");       params.add(fields.get("managerName")); }
        if (fields.containsKey("contactPhone"))     { setClauses.add("contact_phone = ?");      params.add(fields.get("contactPhone")); }
        if (fields.containsKey("contactEmail"))     { setClauses.add("contact_email = ?");      params.add(fields.get("contactEmail")); }
        if (fields.containsKey("parentBranch"))     { setClauses.add("parent_branch = ?");      params.add(fields.get("parentBranch")); }
        if (fields.containsKey("description"))      { setClauses.add("description = ?");        params.add(fields.get("description")); }
        if (fields.containsKey("gst"))              { setClauses.add("gst = ?");               params.add(fields.get("gst")); }
        if (fields.containsKey("pan"))              { setClauses.add("pan = ?");               params.add(fields.get("pan")); }
        if (fields.containsKey("tan"))              { setClauses.add("tan = ?");               params.add(fields.get("tan")); }
        if (fields.containsKey("workingDays"))      { setClauses.add("working_days = ?");       params.add(fields.get("workingDays")); }
        if (fields.containsKey("startTime"))        { setClauses.add("start_time = ?");         params.add(fields.get("startTime")); }
        if (fields.containsKey("endTime"))          { setClauses.add("end_time = ?");           params.add(fields.get("endTime")); }
        if (fields.containsKey("breakDuration"))    { setClauses.add("break_duration = ?");     params.add(fields.get("breakDuration")); }
        if (fields.containsKey("serviceCapacity"))  { setClauses.add("service_capacity = ?");   params.add(fields.get("serviceCapacity")); }
        if (fields.containsKey("holidays"))         { setClauses.add("holidays = ?");           params.add(fields.get("holidays")); }
        if (fields.containsKey("shiftType"))        { setClauses.add("shift_type = ?");         params.add(fields.get("shiftType")); }
        if (fields.containsKey("services"))         { setClauses.add("services = ?");           params.add(fields.get("services")); }
        if (fields.containsKey("partsMarkup"))      { setClauses.add("parts_markup = ?");       params.add(fields.get("partsMarkup")); }
        if (fields.containsKey("laborRate"))        { setClauses.add("labor_rate = ?");         params.add(fields.get("laborRate")); }
        if (fields.containsKey("maxDiscount"))      { setClauses.add("max_discount = ?");       params.add(fields.get("maxDiscount")); }
        if (fields.containsKey("taxType"))          { setClauses.add("tax_type = ?");           params.add(fields.get("taxType")); }
        if (fields.containsKey("latitude"))         { setClauses.add("latitude = ?");           params.add(fields.get("latitude")); }
        if (fields.containsKey("longitude"))        { setClauses.add("longitude = ?");          params.add(fields.get("longitude")); }
        if (fields.containsKey("isInfoAccurate"))   { setClauses.add("is_info_accurate = ?");   params.add(fields.get("isInfoAccurate")); }
        if (fields.containsKey("isDetailsVerified")) { setClauses.add("is_details_verified = ?"); params.add(fields.get("isDetailsVerified")); }
        if (fields.containsKey("isActionUnderstood")) { setClauses.add("is_action_understood = ?"); params.add(fields.get("isActionUnderstood")); }

        if (setClauses.isEmpty()) return; // nothing to update

        setClauses.add("updated_at = NOW()");
        params.add(branchId);

        String sql = "UPDATE branch_master SET " + String.join(", ", setClauses) + " WHERE branch_id = ?";
        jdbcTemplate.update(sql, params.toArray());
    }

    // ── STATUS UPDATE ─────────────────────────────────────────────────────

    public void updateStatus(Long branchId, String status) {
        jdbcTemplate.update(
            "UPDATE branch_master SET status = ?, updated_at = NOW() WHERE branch_id = ?",
            status, branchId);
    }
}
