package com.gms.backend.admin.customerAppointments.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateAppointmentDto {

    @NotBlank(message = "Customer is required")
    private String customer;

    @NotBlank(message = "Branch is required")
    private String branch;

    @NotBlank(message = "Service is required")
    private String service;

    @NotBlank(message = "Appointment date is required")
    private String date;

    @NotBlank(message = "Appointment time is required")
    private String time;

    private String status;
}