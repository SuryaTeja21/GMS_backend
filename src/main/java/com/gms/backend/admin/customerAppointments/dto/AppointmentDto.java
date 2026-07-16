package com.gms.backend.admin.customerAppointments.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AppointmentDto {

    private Long id;

    private Long customerId;

    private String customer;

    private String branch;

    private String service;

    private String date;

    private String time;

    private String status;
}