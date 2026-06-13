package com.gms.backend.admin.employeeManagement.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DashboardDto {

    private Long totalEmployees;
    private Long activeEmployees;
    private Double avgProductivity;

}