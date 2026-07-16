package com.gms.backend.superadmin.systemconfig.controller;

import com.gms.backend.superadmin.systemconfig.dto.SystemConfigurationDTO;
import com.gms.backend.superadmin.systemconfig.service.SystemConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController("superadminSystemconfigSystemConfigurationController")
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
public class SystemConfigurationController {

    private final SystemConfigurationService service;

    @GetMapping("/general")
    public ResponseEntity<?> getGeneral() {
        try {
            return ResponseEntity.ok(
                    service.getGeneral());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error: " + e.getMessage());
        }
    }

    @PatchMapping("/general")
    public ResponseEntity<?> updateGeneral(
            @RequestBody SystemConfigurationDTO dto) {

        return ResponseEntity.ok(
                service.updateGeneral(dto));
    }

    @GetMapping("/security")
    public ResponseEntity<?> getSecurity() {

        return ResponseEntity.ok(
                service.getSecurity());
    }

    @PatchMapping("/security")
    public ResponseEntity<?> updateSecurity(
            @RequestBody SystemConfigurationDTO dto) {

        return ResponseEntity.ok(
                service.updateSecurity(dto));
    }

    @GetMapping("/backup")
    public ResponseEntity<?> getBackup() {

        return ResponseEntity.ok(
                service.getBackup());
    }

    @PatchMapping("/backup")
    public ResponseEntity<?> updateBackup(
            @RequestBody SystemConfigurationDTO dto) {

        return ResponseEntity.ok(
                service.updateBackup(dto));
    }

    @PostMapping("/backup/trigger")
    public ResponseEntity<?> triggerBackup() {

        service.triggerBackup();

        return ResponseEntity.ok(
                "Backup Triggered");
    }

    @GetMapping("/workflows")
    public ResponseEntity<?> getWorkflows() {

        return ResponseEntity.ok(
                service.getWorkflows());
    }

    @PatchMapping("/workflows")
    public ResponseEntity<?> updateWorkflows(
            @RequestBody SystemConfigurationDTO dto) {

        return ResponseEntity.ok(
                service.updateWorkflows(dto));
    }

    @GetMapping("/integrations")
    public ResponseEntity<?> getIntegrations() {

        return ResponseEntity.ok(
                service.getIntegrations());
    }

    @PatchMapping("/integrations")
    public ResponseEntity<?> updateIntegrations(
            @RequestBody SystemConfigurationDTO dto) {

        return ResponseEntity.ok(
                service.updateIntegrations(dto));
    }

    @PostMapping("/email/test")
    public ResponseEntity<?> testEmail(
            @RequestBody java.util.Map<String, String> payload) {

        service.sendTestEmail(payload);

        return ResponseEntity.ok("Email Sent");
    }

    @PostMapping("/sms/test")
    public ResponseEntity<?> testSms(
            @RequestBody java.util.Map<String, String> payload) {

        service.sendTestSms(payload);

        return ResponseEntity.ok("SMS Sent");
    }

    @PutMapping("/payments/{provider}")
    public ResponseEntity<?> updatePayment(
            @PathVariable String provider,
            @RequestBody SystemConfigurationDTO dto) {

        return ResponseEntity.ok(
                service.updatePayment(provider, dto));
    }
}