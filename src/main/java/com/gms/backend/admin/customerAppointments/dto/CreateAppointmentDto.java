package com.gms.backend.admin.customerAppointments.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
public class CreateAppointmentDto {

    @NotNull(message = "Customer is required")
    private Long customerId;

    @NotBlank(message = "Branch is required")
    private String branchName;

    @NotBlank(message = "Service is required")
    private String service;

    @NotNull(message = "Appointment date is required")
    private LocalDate appointmentDate;

    @NotNull(message = "Appointment time is required")
    private LocalTime appointmentTime;
}