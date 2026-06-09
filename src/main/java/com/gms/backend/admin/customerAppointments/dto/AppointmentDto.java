package com.gms.backend.admin.customerAppointments.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDto {

    private Long id;

    private Long customerId;

    private String customerName;

    private String branchName;

    private String service;

    private LocalDate appointmentDate;

    private LocalTime appointmentTime;

    private String status;
}