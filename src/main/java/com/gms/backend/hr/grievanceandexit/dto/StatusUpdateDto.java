package com.gms.backend.hr.grievanceandexit.dto;

import lombok.Data;

@Data
public class StatusUpdateDto {

    private String status;
    private String remarks;
    private String resolutionNote;
}
