package com.gms.backend.superadmin.systemconfig.controller;

import com.gms.backend.superadmin.systemconfig.dto.SystemConfigurationDTO;
import com.gms.backend.superadmin.systemconfig.service.SystemConfigurationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/config")
@RequiredArgsConstructor
public class SystemConfigurationController {

    private final SystemConfigurationService service;

    @GetMapping("/general")
    public ResponseEntity<?> getGeneral() {

        return ResponseEntity.ok(
                service.getGeneral());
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

    @GetMapping("/integrations")
    public ResponseEntity<?> getIntegrations() {

        return ResponseEntity.ok(
                service.getIntegrations());
    }

    @PostMapping("/email/test")
    public ResponseEntity<?> testEmail(
            @RequestParam String email) {

        service.sendTestEmail(email);

        return ResponseEntity.ok("Email Sent");
    }

    @PostMapping("/sms/test")
    public ResponseEntity<?> testSms(
            @RequestParam String mobile) {

        service.sendTestSms(mobile);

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