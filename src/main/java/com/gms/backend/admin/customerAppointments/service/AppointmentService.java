package com.gms.backend.admin.customerAppointments.service;

import com.gms.backend.admin.customerAppointments.dto.AppointmentDto;
import com.gms.backend.admin.customerAppointments.dto.CreateAppointmentDto;
import com.gms.backend.admin.customerAppointments.dto.DropdownDto;
import com.gms.backend.admin.customerAppointments.dto.SummaryDto;
import com.gms.backend.admin.customerAppointments.entity.Appointment;
import com.gms.backend.admin.customerAppointments.entity.CustomerEntity;
import com.gms.backend.admin.customerAppointments.repository.AppointmentRepository;
import com.gms.backend.admin.customerAppointments.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service("adminAppointmentService")
@RequiredArgsConstructor
@Transactional
@SuppressWarnings("all")
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final CustomerService customerService;

    public AppointmentDto createAppointment(
            CreateAppointmentDto dto) {

        CustomerEntity customer =
                customerRepository.findByName(dto.getCustomer())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Customer not found"
                                ));

        Appointment appointment =
                new Appointment();

        appointment.setCustomer(customer);
        appointment.setBranchName(dto.getBranch());
        appointment.setService(dto.getService());
        appointment.setAppointmentDate(java.time.LocalDate.parse(dto.getDate()));
        appointment.setAppointmentTime(java.time.LocalTime.parse(dto.getTime()));
        
        if (dto.getStatus() != null) {
            String status = dto.getStatus();
            String titleCaseStatus = status.substring(0, 1).toUpperCase() + status.substring(1).toLowerCase();
            appointment.setStatus(Appointment.Status.valueOf(titleCaseStatus));
        } else {
            appointment.setStatus(Appointment.Status.Scheduled);
        }

        Appointment saved =
                appointmentRepository.save(appointment);

        customerService
                .incrementAppointmentCount(customer.getId());

        return mapToDto(saved);
    }

    public List<AppointmentDto> getAllAppointments() {

        return appointmentRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }



    public SummaryDto getSummary() {

        long totalCustomers =
                customerRepository.count();

        long totalAppointments =
                appointmentRepository.count();

        long scheduled =
                appointmentRepository
                        .countByStatus(
                                Appointment.Status.Scheduled
                        );

        long completed =
                appointmentRepository
                        .countByStatus(
                                Appointment.Status.Completed
                        );

        return new SummaryDto(
                totalCustomers,
                totalAppointments,
                scheduled,
                completed
        );
    }

    public List<DropdownDto> getBranchDropdown() {

        return Arrays.asList(

                new DropdownDto(
                        1L,
                        "Mumbai Central"
                ),

                new DropdownDto(
                        2L,
                        "Chennai Marina"
                ),

                new DropdownDto(
                        3L,
                        "Hyderabad Showroom"
                )
        );
    }

    public AppointmentDto cancelAppointment(
            Long appointmentId) {

        Appointment appointment =
                appointmentRepository.findById(appointmentId)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Appointment not found"
                                ));

        if (appointment.getStatus() ==
                Appointment.Status.Completed) {

            throw new RuntimeException(
                    "Completed appointment cannot be cancelled"
            );
        }

        if (appointment.getStatus() ==
                Appointment.Status.Cancelled) {

            throw new RuntimeException(
                    "Appointment already cancelled"
            );
        }

        appointment.setStatus(
                Appointment.Status.Cancelled
        );

        Appointment saved =
                appointmentRepository.save(appointment);

        return mapToDto(saved);
    }

    public List<AppointmentDto> searchAppointments(String query) {

        return appointmentRepository
                .searchByBranchOrService(query)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    public List<AppointmentDto> exportAppointments() {

        return appointmentRepository
                .findAll()
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    private AppointmentDto mapToDto(
            Appointment appointment) {

        return new AppointmentDto(
                appointment.getId(),
                appointment.getCustomer().getId(),
                appointment.getCustomer().getName(),
                appointment.getBranchName(),
                appointment.getService(),
                appointment.getAppointmentDate().toString(),
                appointment.getAppointmentTime().toString(),
                appointment.getStatus().name()
        );
    }
}