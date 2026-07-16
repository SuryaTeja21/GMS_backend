package com.gms.backend.superadmin.organizations.service;

import com.gms.backend.superadmin.organizations.dto.DashboardSummaryResponse;
import com.gms.backend.superadmin.organizations.dto.OrganizationRequest;
import com.gms.backend.superadmin.organizations.dto.OrganizationResponse;
import com.gms.backend.superadmin.organizations.dto.OrganizationSettingsResponse;
import com.gms.backend.superadmin.organizations.entity.*;
import com.gms.backend.superadmin.organizations.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service("superadminOrganizationsOrganizationService")
@RequiredArgsConstructor
@SuppressWarnings("all")
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationSettingsRepository settingsRepository;
    private final BranchRepository branchRepository;
    private final EmployeeRepository employeeRepository;
    private final RevenueRepository revenueRepository;
    private final ComplianceRepository complianceRepository;
    /*private final AuditLogRepository auditLogRepository;*/

    public DashboardSummaryResponse getDashboardSummary() {

        DashboardSummaryResponse response = new DashboardSummaryResponse();

        response.setTotalOrganizations(
                organizationRepository.count());

        response.setTotalBranches(
                branchRepository.count());

        Double totalRevenue = revenueRepository.getTotalRevenueSum();
        response.setTotalRevenue(totalRevenue != null ? totalRevenue : 0.0);

        Double complianceRate = complianceRepository.getAverageCompliancePercentage();
        response.setComplianceRate(complianceRate != null ? complianceRate : 0.0);

        return response;
    }

    public List<OrganizationResponse> getOrganizations() {
        List<Organization> organizations = organizationRepository.findAll();
        
        java.util.Map<Long, Long> branchCounts = branchRepository.countBranchesGroupedByOrganization()
                .stream()
                .filter(arr -> arr[0] != null)
                .collect(Collectors.toMap(
                        arr -> ((Number) arr[0]).longValue(),
                        arr -> arr[1] != null ? ((Number) arr[1]).longValue() : 0L,
                        (v1, v2) -> v1
                ));

        java.util.Map<Long, Long> employeeCounts = employeeRepository.countEmployeesGroupedByOrganization()
                .stream()
                .filter(arr -> arr[0] != null)
                .collect(Collectors.toMap(
                        arr -> ((Number) arr[0]).longValue(),
                        arr -> arr[1] != null ? ((Number) arr[1]).longValue() : 0L,
                        (v1, v2) -> v1
                ));

        java.util.Map<Long, Double> revenues = revenueRepository.getRevenuesGroupedByOrganization()
                .stream()
                .filter(arr -> arr[0] != null)
                .collect(Collectors.toMap(
                        arr -> ((Number) arr[0]).longValue(),
                        arr -> arr[1] != null ? ((Number) arr[1]).doubleValue() : 0.0,
                        (v1, v2) -> v1
                ));

        return organizations.stream()
                .map(org -> mapToResponseWithBulkData(org, branchCounts, employeeCounts, revenues))
                .collect(Collectors.toList());
    }

    public List<OrganizationResponse> searchOrganizations(
            String keyword) {
        List<Organization> organizations = organizationRepository
                .findByOrganizationNameContainingIgnoreCase(keyword);

        java.util.Map<Long, Long> branchCounts = branchRepository.countBranchesGroupedByOrganization()
                .stream()
                .filter(arr -> arr[0] != null)
                .collect(Collectors.toMap(
                        arr -> ((Number) arr[0]).longValue(),
                        arr -> arr[1] != null ? ((Number) arr[1]).longValue() : 0L,
                        (v1, v2) -> v1
                ));

        java.util.Map<Long, Long> employeeCounts = employeeRepository.countEmployeesGroupedByOrganization()
                .stream()
                .filter(arr -> arr[0] != null)
                .collect(Collectors.toMap(
                        arr -> ((Number) arr[0]).longValue(),
                        arr -> arr[1] != null ? ((Number) arr[1]).longValue() : 0L,
                        (v1, v2) -> v1
                ));

        java.util.Map<Long, Double> revenues = revenueRepository.getRevenuesGroupedByOrganization()
                .stream()
                .filter(arr -> arr[0] != null)
                .collect(Collectors.toMap(
                        arr -> ((Number) arr[0]).longValue(),
                        arr -> arr[1] != null ? ((Number) arr[1]).doubleValue() : 0.0,
                        (v1, v2) -> v1
                ));

        return organizations.stream()
                .map(org -> mapToResponseWithBulkData(org, branchCounts, employeeCounts, revenues))
                .collect(Collectors.toList());
    }

    public OrganizationResponse createOrganization(
            OrganizationRequest request) {

        String code = request.getOrganizationCode();
        if (code == null || code.trim().isEmpty()) {
            long count = organizationRepository.count();
            long nextNum = count + 1;
            do {
                code = String.format("ORG%03d", nextNum++);
            } while (organizationRepository.existsByOrganizationCode(code));
        }

        if (organizationRepository.existsByOrganizationCode(code)) {
            throw new RuntimeException("Organization Code already exists");
        }

        Organization organization = new Organization();

        organization.setOrganizationCode(code);

        if (request.getUuid() != null && !request.getUuid().trim().isEmpty()) {
            organization.setUuid(request.getUuid());
        } else {
            organization.setUuid(java.util.UUID.randomUUID().toString());
        }

        organization.setOrganizationName(
                request.getOrganizationName());

        organization.setGstNumber(
                request.getGstNumber());

        organization.setFinancialYear(
                request.getFinancialYear());

        organization.setAddress(
                request.getAddress());

        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            organization.setStatus(request.getStatus().toUpperCase());
        } else {
            organization.setStatus("ACTIVE");
        }

        organization.setCreatedAt(
                LocalDateTime.now());

        organization.setUpdatedAt(
                LocalDateTime.now());

        Organization saved =
                organizationRepository.save(organization);

        return mapToResponse(saved);
    }

    public OrganizationResponse getOrganizationById(
            Long organizationId) {

        Organization organization =
                organizationRepository.findById(
                                organizationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Organization Not Found"));

        return mapToResponse(organization);
    }

    public OrganizationResponse updateOrganization(
            Long organizationId,
            OrganizationRequest request) {

        Organization organization =
                organizationRepository.findById(
                                organizationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Organization Not Found"));

        if (request.getUuid() != null && !request.getUuid().trim().isEmpty()) {
            organization.setUuid(request.getUuid());
        } else if (organization.getUuid() == null || organization.getUuid().trim().isEmpty()) {
            organization.setUuid(java.util.UUID.randomUUID().toString());
        }

        organization.setOrganizationName(
                request.getOrganizationName());

        organization.setGstNumber(
                request.getGstNumber());

        organization.setFinancialYear(
                request.getFinancialYear());

        organization.setAddress(
                request.getAddress());

        if (request.getStatus() != null && !request.getStatus().trim().isEmpty()) {
            organization.setStatus(request.getStatus().toUpperCase());
        }

        organization.setUpdatedAt(
                LocalDateTime.now());

        Organization saved = organizationRepository.save(
                organization);

        return mapToResponse(saved);
    }

    public OrganizationSettingsResponse
    getOrganizationSettings(Long organizationId) {

        OrganizationSettings settings =
                settingsRepository
                        .findByOrganizationId(
                                organizationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Settings Not Found"));

        OrganizationSettingsResponse response =
                new OrganizationSettingsResponse();

        response.setEnablePayroll(
                settings.getEnablePayroll());

        response.setEnableAttendance(
                settings.getEnableAttendance());

        response.setMaxBranches(
                settings.getMaxBranches());

        response.setMaxUsers(
                settings.getMaxUsers());

        return response;
    }

    @org.springframework.transaction.annotation.Transactional
    public void deleteOrganization(
            Long organizationId) {

        Organization organization =
                organizationRepository.findById(
                                organizationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Organization Not Found"));

        // Hard delete all associated records
        settingsRepository.deleteByOrganizationId(organizationId);
        branchRepository.deleteByOrganizationId(organizationId);
        employeeRepository.deleteByOrganizationId(organizationId);
        revenueRepository.deleteByOrganizationId(organizationId);
        complianceRepository.deleteByOrganizationId(organizationId);

        // Hard delete the organization itself
        organizationRepository.delete(organization);
    }

    public OrganizationResponse changeOrganizationStatus(
            Long organizationId,
            String status) {

        Organization organization =
                organizationRepository.findById(
                                organizationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Organization Not Found"));

        organization.setStatus(status);

        organization.setUpdatedAt(
                LocalDateTime.now());

        Organization saved = organizationRepository.save(organization);

        return mapToResponse(saved);
    }


    private OrganizationResponse mapToResponse(
            Organization organization) {

        OrganizationResponse response =
                new OrganizationResponse();

        response.setOrganizationId(
                organization.getOrganizationId());

        response.setOrganizationCode(
                organization.getOrganizationCode());

        response.setOrganizationName(
                organization.getOrganizationName());

        response.setUuid(
                organization.getUuid());

        response.setGstNumber(
                organization.getGstNumber());

        response.setFinancialYear(
                organization.getFinancialYear());

        response.setStatus(
                organization.getStatus());

        response.setAddress(
                organization.getAddress());

        response.setBranchCount(
                branchRepository.countByOrganizationId(
                        organization.getOrganizationId()));

        response.setEmployeeCount(
                employeeRepository.countByOrganizationId(
                        organization.getOrganizationId()));

        double revenue = revenueRepository
                .findByOrganizationId(
                        organization.getOrganizationId())
                .map(OrganizationRevenue::getAnnualRevenue)
                .orElse(0.0);

        response.setRevenue(revenue);

        return response;
    }

    private OrganizationResponse mapToResponseWithBulkData(
            Organization organization,
            java.util.Map<Long, Long> branchCounts,
            java.util.Map<Long, Long> employeeCounts,
            java.util.Map<Long, Double> revenues) {

        OrganizationResponse response = new OrganizationResponse();

        response.setOrganizationId(
                organization.getOrganizationId());

        response.setOrganizationCode(
                organization.getOrganizationCode());

        response.setOrganizationName(
                organization.getOrganizationName());

        response.setUuid(
                organization.getUuid());

        response.setGstNumber(
                organization.getGstNumber());

        response.setFinancialYear(
                organization.getFinancialYear());

        response.setStatus(
                organization.getStatus());

        response.setAddress(
                organization.getAddress());

        response.setBranchCount(
                branchCounts.getOrDefault(organization.getOrganizationId(), 0L));

        response.setEmployeeCount(
                employeeCounts.getOrDefault(organization.getOrganizationId(), 0L));

        response.setRevenue(
                revenues.getOrDefault(organization.getOrganizationId(), 0.0));

        return response;
    }

    /* private void saveAudit(
            String action,
            String entity,
            Long entityId) {

        AuditLog audit = new AuditLog();

        audit.setActionType(action);
        audit.setEntityName(entity);
        audit.setEntityId(entityId);
        audit.setPerformedBy("SUPER_ADMIN");
        audit.setCreatedAt(LocalDateTime.now());

        auditLogRepository.save(audit);
    } */

    public byte[] exportOrganizations() {
        List<Organization> organizations =
                organizationRepository.findAll();

        StringBuilder csv = new StringBuilder("Organization ID,Code,Name,GST,Financial Year,Status\n");
        for (Organization org : organizations) {
            csv.append(String.format("%d,%s,%s,%s,%s,%s\n",
                    org.getOrganizationId(),
                    org.getOrganizationCode() != null ? org.getOrganizationCode() : "",
                    org.getOrganizationName() != null ? org.getOrganizationName() : "",
                    org.getGstNumber() != null ? org.getGstNumber() : "",
                    org.getFinancialYear() != null ? org.getFinancialYear() : "",
                    org.getStatus() != null ? org.getStatus() : ""));
        }
        return csv.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
    }

    public void updateOrganizationSettings(
            Long organizationId,
            OrganizationSettings request) {

        OrganizationSettings settings =
                settingsRepository
                        .findByOrganizationId(organizationId)
                        .orElseGet(() -> {

                            OrganizationSettings newSettings =
                                    new OrganizationSettings();

                            newSettings.setOrganizationId(
                                    organizationId);

                            return newSettings;
                        });

        settings.setEnablePayroll(
                request.getEnablePayroll());

        settings.setEnableAttendance(
                request.getEnableAttendance());

        settings.setMaxBranches(
                request.getMaxBranches());

        settings.setMaxUsers(
                request.getMaxUsers());

        settingsRepository.save(settings);

        /*saveAudit(
                "UPDATE_SETTINGS",
                "ORGANIZATION",
                organizationId);*/
    }
}
