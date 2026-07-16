package com.gms.backend.superadmin.organizations.controller;

import com.gms.backend.superadmin.organizations.dto.DashboardSummaryResponse;
import com.gms.backend.superadmin.organizations.dto.OrganizationRequest;
import com.gms.backend.superadmin.organizations.dto.OrganizationResponse;
import com.gms.backend.superadmin.organizations.dto.OrganizationSettingsResponse;
import com.gms.backend.superadmin.organizations.entity.OrganizationSettings;
import com.gms.backend.superadmin.organizations.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("superadminOrganizationsOrganizationController")
@RequestMapping("/api/organizations")
@RequiredArgsConstructor

public class OrganizationController {

    private final OrganizationService organizationService;

    // 1. Dashboard Summary
    @GetMapping("/dashboard-summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {

        return ResponseEntity.ok(
                organizationService.getDashboardSummary());
    }

    // 2. Get All Organizations
    @GetMapping
    public ResponseEntity<List<OrganizationResponse>> getOrganizations() {

        return ResponseEntity.ok(
                organizationService.getOrganizations());
    }

    // 3. Search Organizations
    @GetMapping("/search")
    public ResponseEntity<List<OrganizationResponse>> searchOrganizations(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                organizationService.searchOrganizations(keyword));
    }

    // 4. Create Organization
    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(
            @RequestBody OrganizationRequest request) {

        return ResponseEntity.ok(
                organizationService.createOrganization(request));
    }

    // 5. View Organization Details
    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> getOrganization(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                organizationService.getOrganizationById(id));
    }

    // 6. Update Organization
    @PutMapping("/{id}")
    public ResponseEntity<OrganizationResponse> updateOrganization(
            @PathVariable Long id,
            @RequestBody OrganizationRequest request) {

        return ResponseEntity.ok(
                organizationService.updateOrganization(id, request));
    }

    // 7. Get Organization Settings
    @GetMapping("/{id}/settings")
    public ResponseEntity<OrganizationSettingsResponse> getSettings(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                organizationService.getOrganizationSettings(id));
    }

    // 8. Update Organization Settings
    @PutMapping("/{id}/settings")
    public ResponseEntity<String> updateSettings(
            @PathVariable Long id,
            @RequestBody OrganizationSettings settings) {

        organizationService.updateOrganizationSettings(id, settings);

        return ResponseEntity.ok(
                "Organization Settings Updated Successfully");
    }

    // 9. Delete Organization
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteOrganization(
            @PathVariable Long id) {

        organizationService.deleteOrganization(id);

        return ResponseEntity.ok(
                "Organization Deleted Successfully");
    }

    // 9b. Change Status
    @PutMapping("/{id}/status")
    public ResponseEntity<OrganizationResponse> changeStatus(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, String> body) {
        String status = body.get("status");
        return ResponseEntity.ok(
                organizationService.changeOrganizationStatus(id, status));
    }

    // 10. Export Organizations
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportOrganizations() {

        byte[] bytes = organizationService.exportOrganizations();

        return ResponseEntity.ok()
                .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=organizations.csv")
                .contentType(org.springframework.http.MediaType.parseMediaType("application/csv"))
                .body(bytes);
    }
}