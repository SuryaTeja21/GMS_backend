package com.gms.backend.admin.customerAppointments.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDto {

    private Long id;

    private String name;

    private String vehicle;

    private String phone;

    private String email;

    private Integer appointments;

    private LocalDate lastVisit;

    private String status;
}