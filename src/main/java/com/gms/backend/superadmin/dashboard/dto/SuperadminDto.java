package com.gms.backend.superadmin.dashboard.dto;

import lombok.Data;

@Data
class DashboardSummaryDTO {
    private int organizations;
    private int branches;
    private int employees;
    private double revenue;
    private int approvals;
    private double systemHealth;
}

@Data
class RevenueDTO {
    private String branch;
    private double revenue;
}

@Data
class LiveOperationDTO {
    private int jobs;
    private int waiting;
    private int activeUsers;
}

@Data
class ApprovalDTO {
    private Long id;
    private String type;
    private String status;
}

@Data
class AlertDTO {
    private Long id;
    private String title;
    private String severity;
}

@Data
class NotificationDTO {
    private Long id;
    private String title;
    private boolean read;
}

@Data
class QuickActionDTO {
    private String name;
    private String action;
}

@Data
class AutoRefreshDTO {
    private boolean enabled;
    private int intervalSeconds;
}

@Data
class SearchDTO {
    private String type;
    private String name;
}

@Data
class SystemConfigDTO {
    private String timezone;
    private String currency;
    private boolean autoBackup;
}

@Data
class AuditDTO {
    private String user;
    private String action;
    private String timestamp;
}