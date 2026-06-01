package com.gms.backend.admin.customerAppointments.controller;

import com.gms.backend.admin.customerAppointments.dto.AppointmentDto;
import com.gms.backend.admin.customerAppointments.dto.CreateAppointmentDto;
import com.gms.backend.admin.customerAppointments.service.AppointmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService service;

    @PostMapping
    public ResponseEntity<AppointmentDto> create(@Valid @RequestBody CreateAppointmentDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createAppointment(dto));
    }

    @GetMapping
    public ResponseEntity<List<AppointmentDto>> listAll() {
        return ResponseEntity.ok(service.listAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentDto> get(@PathVariable Long id) {
        return ResponseEntity.ok(service.getAppointment(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppointmentDto> update(@PathVariable Long id, @Valid @RequestBody CreateAppointmentDto dto) {
        return ResponseEntity.ok(service.updateAppointment(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteAppointment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/by-customer/{customerId}")
    public ResponseEntity<List<AppointmentDto>> listByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(service.listByCustomer(customerId));
    }
}

