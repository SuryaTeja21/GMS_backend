package com.gms.backend.admin.customerAppointments.controller;

import com.gms.backend.admin.customerAppointments.dto.AppointmentDto;
import com.gms.backend.admin.customerAppointments.dto.DropdownDto;
import com.gms.backend.admin.customerAppointments.dto.SummaryDto;
import com.gms.backend.admin.customerAppointments.service.AppointmentService;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController("adminAppointmentController")
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;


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