package com.gms.backend.admin.customerAppointments.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDto {
    private Long id;
    private Long customerId;
    private OffsetDateTime appointmentTime;
    private String status;
    private String notes;
    private OffsetDateTime createdAt;
}

