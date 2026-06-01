package com.gms.backend.admin.customerAppointments.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
@NoArgsConstructor
public class CreateAppointmentDto {

    @NotNull
    private Long customerId;

    @NotNull
    private OffsetDateTime appointmentTime;

    private String notes;

    private String status;
}

