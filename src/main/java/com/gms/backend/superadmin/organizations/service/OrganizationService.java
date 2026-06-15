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

@Service
@RequiredArgsConstructor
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

        double totalRevenue = revenueRepository.findAll()
                .stream()
                .mapToDouble(r ->
                        r.getAnnualRevenue() == null ? 0 :
                                r.getAnnualRevenue())
                .sum();

        response.setTotalRevenue(totalRevenue);

        double complianceRate = complianceRepository.findAll()
                .stream()
                .mapToDouble(c ->
                        c.getCompliancePercentage() == null ? 0 :
                                c.getCompliancePercentage())
                .average()
                .orElse(0);

        response.setComplianceRate(complianceRate);

        return response;
    }

    public List<OrganizationResponse> getOrganizations() {

        return organizationRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<OrganizationResponse> searchOrganizations(
            String keyword) {

        return organizationRepository
                .findByOrganizationNameContainingIgnoreCase(keyword)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void createOrganization(
            OrganizationRequest request) {

        if (organizationRepository
                .existsByOrganizationCode(
                        request.getOrganizationCode())) {

            throw new RuntimeException(
                    "Organization Code already exists");
        }

        Organization organization = new Organization();

        organization.setOrganizationCode(
                request.getOrganizationCode());

        organization.setOrganizationName(
                request.getOrganizationName());

        organization.setGstNumber(
                request.getGstNumber());

        organization.setFinancialYear(
                request.getFinancialYear());

        organization.setAddress(
                request.getAddress());

        organization.setCity(
                request.getCity());

        organization.setState(
                request.getState());

        organization.setCountry(
                request.getCountry());

        organization.setStatus("ACTIVE");

        organization.setCreatedAt(
                LocalDateTime.now());

        organization.setUpdatedAt(
                LocalDateTime.now());

        Organization saved =
                organizationRepository.save(organization);

       /* saveAudit(
                "CREATE",
                "ORGANIZATION",
                saved.getOrganizationId());*/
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

    public void updateOrganization(
            Long organizationId,
            OrganizationRequest request) {

        Organization organization =
                organizationRepository.findById(
                                organizationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Organization Not Found"));

        organization.setOrganizationName(
                request.getOrganizationName());

        organization.setGstNumber(
                request.getGstNumber());

        organization.setFinancialYear(
                request.getFinancialYear());

        organization.setAddress(
                request.getAddress());

        organization.setCity(
                request.getCity());

        organization.setState(
                request.getState());

        organization.setCountry(
                request.getCountry());

        organization.setUpdatedAt(
                LocalDateTime.now());

        organizationRepository.save(
                organization);

        /*saveAudit(
                "UPDATE",
                "ORGANIZATION",
                organizationId);*/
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

    public void deleteOrganization(
            Long organizationId) {

        Organization organization =
                organizationRepository.findById(
                                organizationId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Organization Not Found"));

        organization.setStatus("INACTIVE");

        organization.setUpdatedAt(
                LocalDateTime.now());

        organizationRepository.save(
                organization);

        /*saveAudit(
                "DELETE",
                "ORGANIZATION",
                organizationId);*/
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

        response.setGstNumber(
                organization.getGstNumber());

        response.setFinancialYear(
                organization.getFinancialYear());

        response.setStatus(
                organization.getStatus());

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
    }*/

    public void exportOrganizations() {
        List<Organization> organizations =
                organizationRepository.findAll();

        System.out.println(
                "Exporting Organizations : "
                        + organizations.size());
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
