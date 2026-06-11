package com.gms.backend.superadmin.systemconfig.dto;

import lombok.Data;
import java.time.LocalTime;

@Data
public class SystemConfigurationDTO {

    // General Settings
    private String systemName;
    private String supportEmail;
    private String timezone;
    private String dateFormat;
    private Integer retentionPeriodYears;

    // SMTP
    private String smtpHost;
    private Integer smtpPort;
    private String smtpUsername;
    private Boolean smtpSslEnabled;

    // SMS
    private String smsProvider;
    private String smsSenderId;

    // Payment
    private String providerName;
    private String credentialsJson;
    private Boolean paymentActive;

    // Security
    private Integer sessionTimeout;
    private Integer maxConcurrentSessions;
    private Integer failedLoginLimit;
    private Integer passwordExpiryDays;
    private Boolean mfaEnabled;

    // Backup
    private String frequency;
    private String backupTime;
    private Integer retentionPeriodDays;
    private String lastRunStatus;

    // Workflow
    private String requestType;
    private String hierarchyPath;
    private Integer slaHighPriorityHours;
    private Integer slaMediumPriorityHours;
}