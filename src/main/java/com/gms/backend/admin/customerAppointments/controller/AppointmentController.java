package com.gms.backend.admin.customerAppointments.controller;

import com.gms.backend.admin.customerAppointments.dto.AppointmentDto;
import com.gms.backend.admin.customerAppointments.dto.CreateAppointmentDto;
import com.gms.backend.admin.customerAppointments.dto.CustomerDto;
import com.gms.backend.admin.customerAppointments.dto.DropdownDto;
import com.gms.backend.admin.customerAppointments.dto.SummaryDto;
import com.gms.backend.admin.customerAppointments.service.AppointmentService;
import com.gms.backend.admin.customerAppointments.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final CustomerService customerService;

    /**
     * Create Appointment
     */
    @PostMapping("/appointments")
    public ResponseEntity<AppointmentDto> createAppointment(
            @Valid @RequestBody CreateAppointmentDto dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(appointmentService.createAppointment(dto));
    }

    /**
     * Appointment Table Data
     */
    @GetMapping("/appointments")
    public ResponseEntity<List<AppointmentDto>> getAllAppointments() {

        return ResponseEntity.ok(
                appointmentService.getAllAppointments()
        );
    }

    /**
     * Dashboard Summary
     */
    @GetMapping("/dashboard/summary")
    public ResponseEntity<SummaryDto> getSummary() {

        return ResponseEntity.ok(
                appointmentService.getSummary()
        );
    }


    /**
     * Branch Dropdown
     * Temporary data until Branch table is available
     */
    @GetMapping("/branches/dropdown")
    public ResponseEntity<List<DropdownDto>> getBranches() {

        return ResponseEntity.ok(
                appointmentService.getBranchDropdown()
        );
    }



    /**
     * Cancel Appointment
     *
     * SCHEDULED -> CANCELLED
     * COMPLETED -> NOT ALLOWED
     * CANCELLED -> ALREADY CANCELLED
     */
    @PutMapping("/appointments/{id}/cancel")
    public ResponseEntity<AppointmentDto> cancelAppointment(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                appointmentService.cancelAppointment(id)
        );
    }

    @GetMapping("/search")
    public ResponseEntity<List<AppointmentDto>> searchAppointments(
            @RequestParam String query) {

        return ResponseEntity.ok(
                appointmentService.searchAppointments(query)
        );
    }

    @GetMapping("/export")
    public ResponseEntity<List<AppointmentDto>> exportAppointments() {

        return ResponseEntity.ok(
                appointmentService.exportAppointments()
        );
    }
}