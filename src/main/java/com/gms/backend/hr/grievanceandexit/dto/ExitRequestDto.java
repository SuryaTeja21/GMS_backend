package com.gms.backend.hr.grievanceandexit.dto;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ExitRequestDto {
    private String employeeId;
    private String employeeName;
    private String role;
    private String reason;
    private Integer noticePeriod;
    private LocalDate lastWorkingDate;
}
