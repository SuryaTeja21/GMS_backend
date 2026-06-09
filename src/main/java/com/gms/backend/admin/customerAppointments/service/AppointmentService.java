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

@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final CustomerRepository customerRepository;
    private final CustomerService customerService;

    public AppointmentDto createAppointment(
            CreateAppointmentDto dto) {

        CustomerEntity customer =
                customerRepository.findById(dto.getCustomerId())
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Customer not found"
                                ));

        Appointment appointment =
                new Appointment();

        appointment.setCustomer(customer);
        appointment.setBranchName(dto.getBranchName());
        appointment.setService(dto.getService());
        appointment.setAppointmentDate(dto.getAppointmentDate());
        appointment.setAppointmentTime(dto.getAppointmentTime());
        appointment.setStatus(
                Appointment.Status.SCHEDULED
        );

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
                                Appointment.Status.SCHEDULED
                        );

        long completed =
                appointmentRepository
                        .countByStatus(
                                Appointment.Status.COMPLETED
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
                Appointment.Status.COMPLETED) {

            throw new RuntimeException(
                    "Completed appointment cannot be cancelled"
            );
        }

        if (appointment.getStatus() ==
                Appointment.Status.CANCELLED) {

            throw new RuntimeException(
                    "Appointment already cancelled"
            );
        }

        appointment.setStatus(
                Appointment.Status.CANCELLED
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
                appointment.getAppointmentDate(),
                appointment.getAppointmentTime(),
                appointment.getStatus().name()

        );
    }
}