package com.gms.backend.superadmin.auditlogs.dto;

import lombok.Data;

@Data
public class AuditLogRequestDto {
    private String action;
    private String actionType;
    private String resourceType;
    private String entityName;
    private Long entityId;
    private String performedBy;
    private String ipAddress;
    private String result;
    private String description;
    private String oldValue;
    private String newValue;
    private String deviceInfo;
}
