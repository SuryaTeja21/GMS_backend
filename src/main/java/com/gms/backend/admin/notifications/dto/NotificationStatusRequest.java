package com.gms.backend.admin.notifications.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class NotificationStatusRequest {

    @NotBlank(message = "Status is required")
    private String status;
}
