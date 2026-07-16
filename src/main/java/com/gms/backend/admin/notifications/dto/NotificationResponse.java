package com.gms.backend.admin.notifications.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class NotificationResponse {
    private Long id;
    private String type;
    private String message;
    private LocalDateTime createdAt;
    private Boolean isRead;
}
