package com.gms.backend.admin.customerAppointments.service;

import com.gms.backend.admin.customerAppointments.dto.AppointmentDto;
import com.gms.backend.admin.customerAppointments.dto.CreateAppointmentDto;
import com.gms.backend.admin.customerAppointments.entity.Appointment;
import com.gms.backend.admin.customerAppointments.entity.CustomerEntity;
import com.gms.backend.admin.customerAppointments.repository.AppointmentRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository repo;
    private final CustomerService customerService;

    @Transactional
    public AppointmentDto createAppointment(CreateAppointmentDto dto) {
        CustomerEntity customer = customerService.findEntity(dto.getCustomerId());
        Appointment a = new Appointment();
        a.setCustomer(customer);
        a.setAppointmentTime(dto.getAppointmentTime());
        a.setNotes(dto.getNotes());
        a.setStatus(dto.getStatus() == null ? "SCHEDULED" : dto.getStatus());
        Appointment saved = repo.save(a);
        return toDto(saved);
    }

    public AppointmentDto getAppointment(Long id) {
        return repo.findById(id).map(this::toDto).orElseThrow(() -> new RuntimeException("Appointment not found: " + id));
    }

    @Transactional
    public AppointmentDto updateAppointment(Long id, CreateAppointmentDto dto) {
        Appointment a = repo.findById(id).orElseThrow(() -> new RuntimeException("Appointment not found: " + id));
        if (!a.getCustomer().getId().equals(dto.getCustomerId())) {
            CustomerEntity customer = customerService.findEntity(dto.getCustomerId());
            a.setCustomer(customer);
        }
        a.setAppointmentTime(dto.getAppointmentTime());
        a.setNotes(dto.getNotes());
        a.setStatus(dto.getStatus() == null ? a.getStatus() : dto.getStatus());
        Appointment saved = repo.save(a);
        return toDto(saved);
    }

    @Transactional
    public void deleteAppointment(Long id) {
        repo.deleteById(id);
    }

    public List<AppointmentDto> listByCustomer(Long customerId) {
        CustomerEntity customer = customerService.findEntity(customerId);
        return repo.findByCustomer(customer).stream().map(this::toDto).collect(Collectors.toList());
    }

    public List<AppointmentDto> listAll() {
        return repo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }

    private AppointmentDto toDto(Appointment a) {
        return new AppointmentDto(a.getId(), a.getCustomer().getId(), a.getAppointmentTime(), a.getStatus(), a.getNotes(), a.getCreatedAt());
    }
}

