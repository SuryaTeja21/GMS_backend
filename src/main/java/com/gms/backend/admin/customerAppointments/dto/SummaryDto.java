package com.gms.backend.admin.customerAppointments.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SummaryDto {

    private long totalCustomers;

    private long totalAppointments;

    private long scheduled;

    private long completed;
}